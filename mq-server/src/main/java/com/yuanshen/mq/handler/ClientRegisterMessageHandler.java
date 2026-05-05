package com.yuanshen.mq.handler;

import com.yuanshen.mq.model.ClientRegisterServerMessage;
import com.yuanshen.mq.service.AuthService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
@ChannelHandler.Sharable
public class ClientRegisterMessageHandler extends SimpleChannelInboundHandler<ClientRegisterServerMessage> {

    @Autowired
    private AuthService authService;


    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, ClientRegisterServerMessage clientRegisterServerMessage) throws Exception {
        authService.tryClientRegister(clientRegisterServerMessage,channelHandlerContext.channel());
    }
}
