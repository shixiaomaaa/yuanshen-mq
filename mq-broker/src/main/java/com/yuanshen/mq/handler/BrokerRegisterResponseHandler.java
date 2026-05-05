package com.yuanshen.mq.handler;

import com.yuanshen.mq.model.BrokerRegisterResponseMessage;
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
public class BrokerRegisterResponseHandler extends SimpleChannelInboundHandler<BrokerRegisterResponseMessage> {
    private ConcurrentHashMap<Long, Promise<Object>> sequenceIDPromiseHashMap=new ConcurrentHashMap<>();


    public void putPromiseMap(Long sequenceId,Promise<Object> promise){
        sequenceIDPromiseHashMap.put(sequenceId,promise);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, BrokerRegisterResponseMessage brokerRegisterResponseMessage) throws Exception {
        Promise<Object> promise = sequenceIDPromiseHashMap.remove(brokerRegisterResponseMessage.getSequenceId());
        if(promise==null)return;
        if(brokerRegisterResponseMessage.getCode()==200){
            promise.setSuccess(brokerRegisterResponseMessage.getData());
        }else{
            promise.setFailure(brokerRegisterResponseMessage.getThrowable());
        }
    }
}
