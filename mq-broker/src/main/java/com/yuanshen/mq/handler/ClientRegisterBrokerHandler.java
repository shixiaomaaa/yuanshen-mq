package com.yuanshen.mq.handler;


import com.yuanshen.mq.model.ClientRegisterBrokerMessage;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.springframework.stereotype.Component;

@Component
@ChannelHandler.Sharable
public class ClientRegisterBrokerHandler extends SimpleChannelInboundHandler<ClientRegisterBrokerMessage> {


    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, ClientRegisterBrokerMessage clientRegisterBrokerMessage) throws Exception {
        channelHandlerContext.channel().writeAndFlush(clientRegisterBrokerMessage);
    }
}
