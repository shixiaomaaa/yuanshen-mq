package com.yuanshen.mq.handler;

import com.yuanshen.mq.service.TopicService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
@ChannelHandler.Sharable
public class ClientUnRegisterHandler extends ChannelInboundHandlerAdapter {
    @Autowired
    TopicService topicService;


    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        topicService.clientUnRegister(ctx.channel());
        super.channelInactive(ctx);
    }
}
