package com.yuanshen.mq.handle;

import com.yuanshen.mq.model.ClientRegisterServerResponseMessage;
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
public class LoginResponseHandle extends SimpleChannelInboundHandler<ClientRegisterServerResponseMessage>{
    private ConcurrentHashMap<Long, Promise<Object>> sequenceIdPromise=new ConcurrentHashMap<>();


    public void putSequenceIdPromise(Long sequenceId,Promise<Object>promise){
        sequenceIdPromise.put(sequenceId,promise);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, ClientRegisterServerResponseMessage clientRegisterServerResponseMessage) throws Exception {
        Promise<Object> promise = sequenceIdPromise.remove(clientRegisterServerResponseMessage.getSequenceId());
        if(promise==null)return;
        if(clientRegisterServerResponseMessage.getCode()==200){
            promise.setSuccess(clientRegisterServerResponseMessage.getData());
            log.info("当前Application在线数量：{}", clientRegisterServerResponseMessage.getConcurrentApplicationNameNumber());
            log.info("总client在线数量：{}", clientRegisterServerResponseMessage.getTotalConnectNumber());
        }else{
            promise.setFailure(clientRegisterServerResponseMessage.getThrowable());
            channelHandlerContext.channel().close();
        }
    }
}
