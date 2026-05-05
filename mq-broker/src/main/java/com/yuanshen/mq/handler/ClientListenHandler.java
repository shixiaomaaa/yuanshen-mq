package com.yuanshen.mq.handler;

import com.yuanshen.mq.model.ClientListenMessage;
import com.yuanshen.mq.service.TopicService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
@ChannelHandler.Sharable
public class ClientListenHandler extends SimpleChannelInboundHandler<ClientListenMessage> {
    @Autowired
    private TopicService topicService;


    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, ClientListenMessage clientListenMessage) throws Exception {
        topicService.consumeMessage(channelHandlerContext.channel(),clientListenMessage);
    }
}
