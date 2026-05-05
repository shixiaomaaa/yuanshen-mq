package com.yuanshen.mq.handle;

import com.yuanshen.mq.model.BrokerRegisterResponseMessage;
import com.yuanshen.mq.model.TopicRegisterResponseMessage;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.concurrent.Promise;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;


@Component
@Slf4j
@ChannelHandler.Sharable
public class TopicRegisterResponseHandler extends SimpleChannelInboundHandler<TopicRegisterResponseMessage> {

    private ConcurrentHashMap<Long, Promise<Object>> sequenceIdPromiseMap=new ConcurrentHashMap<>();

    public void put(Long sequenceId,Promise<Object> promise){
        sequenceIdPromiseMap.put(sequenceId,promise);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, TopicRegisterResponseMessage topicRegisterResponseMessage) throws Exception {
        Promise<Object> promise = sequenceIdPromiseMap.remove(topicRegisterResponseMessage.getSequenceId());
        if(promise==null)return;

        if(200==topicRegisterResponseMessage.getCode()){
            promise.setSuccess(topicRegisterResponseMessage.getData());
        }else{
            promise.setFailure(topicRegisterResponseMessage.getThrowable());
        }
    }
}
