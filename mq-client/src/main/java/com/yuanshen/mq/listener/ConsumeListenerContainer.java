package com.yuanshen.mq.listener;

import com.alibaba.fastjson.JSON;
import com.yuanshen.mq.ConnectBrokerStart;
import com.yuanshen.mq.ConnectServerStart;
import com.yuanshen.mq.container.SequenceIdPromiseContainer;
import com.yuanshen.mq.handle.TopicRegisterResponseHandler;
import com.yuanshen.mq.model.*;
import com.yuanshen.mq.utils.IdWorkerUtil;
import io.netty.channel.Channel;
import io.netty.util.concurrent.DefaultPromise;
import io.netty.util.concurrent.Promise;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.SmartLifecycle;

import java.util.concurrent.TimeUnit;


//监听器容器
//用于拉取消息和处理消息
@Data
@Slf4j
public class ConsumeListenerContainer implements SmartLifecycle {
    private volatile boolean running = false;

    private ApplicationContext applicationContext;
    private YuanShenMqListener yuanShenMqListener;
    private ConnectServerStart connectServerStart;
    private ConnectBrokerStart connectBrokerStart;
    private TopicRegisterResponseHandler topicRegisterResponseHandler;
    private SequenceIdPromiseContainer sequenceIdPromiseContainer;


    private void init() {
        connectBrokerStart = applicationContext.getBean(ConnectBrokerStart.class);
        connectServerStart = applicationContext.getBean(ConnectServerStart.class);
        topicRegisterResponseHandler = applicationContext.getBean(TopicRegisterResponseHandler.class);
        sequenceIdPromiseContainer = applicationContext.getBean(SequenceIdPromiseContainer.class);
    }

    public <T> ConsumeListenerContainer(ApplicationContext applicationContext, YuanShenMqListener<T> yuanShenMqListener) {
        this.applicationContext = applicationContext;
        this.yuanShenMqListener = yuanShenMqListener;
    }

    //IOC容器装配完后运行
    //1、topic注册到broker中
    //2、轮询查找topic对应的消息
    @Override
    public void start() {
        if (running) return;
        //初始化
        init();
        connectBrokerStart.registerTopic(yuanShenMqListener.getTopic());
        running = true;

        //开始长轮询获取数据
        new Thread(() -> {
            startLongTimeQuire();
        }).start();
    }

    public void startLongTimeQuire() {
        while (true) {
            //确保连接建立
            Channel serverChannel = connectServerStart.start();
            Channel channel = connectBrokerStart.start();
            if(serverChannel==null || !serverChannel.isActive() || channel==null || !channel.isActive()){
                try {
                    Thread.sleep(1000);
                    continue;
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
            //确保topic被注册
            connectBrokerStart.registerTopic(yuanShenMqListener.getTopic());

            //构建取消息对象
            ClientListenMessage listenMessage = new ClientListenMessage();
            listenMessage.setTopic(yuanShenMqListener.getTopic());
            long uuid = IdWorkerUtil.getInstance().nextId();
            listenMessage.setSequenceId(uuid);

            //发送
            Promise<Object> promise = new DefaultPromise<>(channel.eventLoop());
            sequenceIdPromiseContainer.put(uuid, promise);
            channel.writeAndFlush(listenMessage);

            //等待处理
            try {
                promise.await(10,TimeUnit.MINUTES);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            if (promise.isSuccess()) {
                Object message = promise.getNow();
                if (message != null) {
                    if (message instanceof OnceMqMessage onceMqMessage)
                        try {
                            yuanShenMqListener.onMessage(JSON.parseObject((String) onceMqMessage.getData(),yuanShenMqListener.getType()));
                        }catch (Exception e){
                            log.error(e.getMessage());
                        }

                    else if (message instanceof AckSendResponseMessage ackSendResponseMessage) {
                        AckResponseMessage ackResponseMessage = new AckResponseMessage();
                        ackResponseMessage.setSequenceId(ackSendResponseMessage.getAckSequenceId());
                        try {
                            yuanShenMqListener.onMessage(JSON.parseObject((String) ackSendResponseMessage.getData(),yuanShenMqListener.getType()));
                            ackResponseMessage.setAck(true);
                        } catch (Exception e) {
                            e.printStackTrace();
                            ackResponseMessage.setAck(false);
                        } finally {
                            channel.writeAndFlush(ackResponseMessage);
                        }

                    }

                }
            } else {
                if(promise.cause()!=null)log.error(promise.cause().getMessage());
            }

        }

    }




    //结束时运行
    @Override
    public void stop() {
        running = false;
    }

    //是否在运行
    @Override
    public boolean isRunning() {
        return running;
    }
}
