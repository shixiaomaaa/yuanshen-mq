package com.yuanshen.mq.service.impl;

import com.yuanshen.mq.container.SequenceIdPromiseContainer;
import com.yuanshen.mq.enums.MessageTypeEnum;
import com.yuanshen.mq.model.AckResponseMessage;
import com.yuanshen.mq.model.AckSendMessage;
import com.yuanshen.mq.model.AckSendResponseMessage;
import com.yuanshen.mq.model.Message;
import com.yuanshen.mq.properties.MqClientProperties;
import com.yuanshen.mq.service.MessageService;
import com.yuanshen.mq.utils.IdWorkerUtil;
import io.netty.channel.Channel;
import io.netty.util.concurrent.DefaultPromise;
import io.netty.util.concurrent.Promise;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;


@Service("17")
@Slf4j
public class AckMessageServiceImpl implements MessageService {
    @Autowired
    private SequenceIdPromiseContainer sequenceIdPromiseContainer;


    @Override
    public boolean execute(Message message, Channel channel) {


        Promise<Object>promise=new DefaultPromise<>(channel.eventLoop());
        long sequenceId = IdWorkerUtil.getInstance().nextId();
        sequenceIdPromiseContainer.put(sequenceId,promise);

        AckSendMessage ackSendMessage = (AckSendMessage) message;
        AckSendResponseMessage ackSendResponseMessage=new AckSendResponseMessage();
        BeanUtils.copyProperties(ackSendMessage,ackSendResponseMessage);
        ackSendResponseMessage.setMessageType(ackSendResponseMessage.getMessageType());
        ackSendResponseMessage.setAckSequenceId(sequenceId);
        channel.writeAndFlush(ackSendResponseMessage);
        try {
            promise.await(ackSendMessage.getConsumerTimeout(), TimeUnit.MILLISECONDS);
            if(promise.isSuccess()){
                return true;
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
            return false;
        }finally {
            sequenceIdPromiseContainer.remove(sequenceId);
        }
        return false;
    }
}
