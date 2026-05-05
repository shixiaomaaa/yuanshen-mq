package com.yuanshen.mq.service.impl;


import com.yuanshen.mq.container.SequenceIdPromiseContainer;
import com.yuanshen.mq.enums.MessageTypeEnum;
import com.yuanshen.mq.model.AckSendMessage;
import com.yuanshen.mq.model.AckSendResponseMessage;
import com.yuanshen.mq.model.Message;
import com.yuanshen.mq.model.SpeedLimitMessage;
import com.yuanshen.mq.service.MessageService;
import com.yuanshen.mq.utils.IdWorkerUtil;
import io.netty.channel.Channel;
import io.netty.util.concurrent.DefaultPromise;
import io.netty.util.concurrent.Promise;
import lombok.Synchronized;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service("22")
public class SpeedLimitMessageServiceImpl implements MessageService {
    @Autowired
    private SequenceIdPromiseContainer sequenceIdPromiseContainer;


    @Override
    @Synchronized
    public boolean execute(Message message, Channel channel) {
        Promise<Object> promise=new DefaultPromise<>(channel.eventLoop());
        long sequenceId = IdWorkerUtil.getInstance().nextId();
        sequenceIdPromiseContainer.put(sequenceId,promise);
        SpeedLimitMessage speedLimitMessage = (SpeedLimitMessage) message;
        AckSendResponseMessage ackSendResponseMessage=new AckSendResponseMessage();
        BeanUtils.copyProperties(speedLimitMessage,ackSendResponseMessage);
        ackSendResponseMessage.setMessageType(ackSendResponseMessage.getMessageType());
        ackSendResponseMessage.setAckSequenceId(sequenceId);
        channel.writeAndFlush(ackSendResponseMessage);
        try {
            promise.await(1, TimeUnit.MINUTES);
            if(promise.isSuccess()){
                Thread.sleep(speedLimitMessage.getSpeed());
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
            return true;
        }finally {
            sequenceIdPromiseContainer.remove(sequenceId);
        }
        return true;
    }
}
