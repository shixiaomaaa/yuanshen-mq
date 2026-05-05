package com.yuanshen.mq.observer;

import com.yuanshen.mq.model.AckSendMessage;
import com.yuanshen.mq.model.Message;
import com.yuanshen.mq.model.NoMessageResponseMessage;
import com.yuanshen.mq.properties.MqClientProperties;
import com.yuanshen.mq.utils.SpringContextUtil;
import io.netty.channel.Channel;
import io.netty.util.concurrent.DefaultEventExecutor;
import io.netty.util.concurrent.DefaultPromise;
import io.netty.util.concurrent.Promise;
import io.netty.util.concurrent.ScheduledFuture;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;


@Slf4j
public class SubjectImpl implements Subject {
    private final Queue<Observer> observers = new ConcurrentLinkedQueue<>(); //待处理的对象
    private final Queue<Message> messages = new ConcurrentLinkedQueue<>(); //待处理的messages

    private final ConcurrentHashMap<Observer, ScheduledFuture<?>> observerScheduledMap = new ConcurrentHashMap<>();
    @Override
    public void addObserver(Observer observer, Channel channel) {
        observers.add(observer);

        //开启一个延迟任务，10秒后若无消费则返回NoMessage
        ScheduledFuture<?> schedule = channel.eventLoop().schedule(() -> {
            boolean remove = observers.remove(observer);
            if (remove && observer.getChannel().isActive()) {
                observer.sendNoMessageResponseMessage();
            }
        }, 10, TimeUnit.MINUTES);

        observerScheduledMap.put(observer, schedule);

        new Thread(() -> {
            notifyObserver();
        }).start();
    }


    @Override
    public void addMessage(Message message) {
        messages.add(message);
        new Thread(() -> {
            notifyObserver();
        }).start();
    }

    @Override
    public void notifyObserver() {
        //存在待消费的channel 和 待消费的消息 则消费
        while (!observers.isEmpty() && !messages.isEmpty()) {
            Observer observer = observers.poll();
            if (observer!=null) {
                Channel channel = observer.getChannel();
                if (channel.isActive()) {
                    Message message = messages.poll();
                    //解决并发场景下message为空情况
                    if (message == null) {
                        observers.add(observer);
                        continue;
                    }
                    ScheduledFuture<?> scheduledFuture = observerScheduledMap.remove(observer);
                    if (scheduledFuture != null) scheduledFuture.cancel(false); //取消延迟任务


                    if (log.isDebugEnabled()) log.debug("{} start to push consumer", message);
                    boolean b = observer.onMessage(message);
                    if (!b) {
                        if (message instanceof AckSendMessage) {

                            AckSendMessage ackSendMessage = (AckSendMessage) message;
                            MqClientProperties mqClientProperties = SpringContextUtil.getBean("mqClientProperties", MqClientProperties.class);
                            if (ackSendMessage.getRetryCount() > 0) {
                                ackSendMessage.setRetryCount(ackSendMessage.getRetryCount() - 1);
                                log.warn("{} push consumer with nack,remain count:{}", message, ackSendMessage.getRetryCount());
                                channel.eventLoop().schedule(() -> addMessage(message), mqClientProperties.getAckMessageConsumerRetryTime(), TimeUnit.MILLISECONDS);
                            } else if (ackSendMessage.getRetryCount() == -1) {
                                log.warn("{} push consumer with nack,remain count:{}", message, ackSendMessage.getRetryCount());
                                channel.eventLoop().schedule(() -> addMessage(message), mqClientProperties.getAckMessageConsumerRetryTime(), TimeUnit.MILLISECONDS);

                            }

                        }
                    } else {
                        if (log.isDebugEnabled()) log.debug("{} push consumer success", message);
                    }
                }
            }
        }
    }
}
