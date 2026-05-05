package com.yuanshen.mq.hanlder;

import com.yuanshen.mq.model.HurtMessage;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.springframework.stereotype.Component;


@Component
@ChannelHandler.Sharable
public class HeartMessageHandler extends SimpleChannelInboundHandler<HurtMessage> {
    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, HurtMessage hurtMessage) throws Exception {
        hurtMessage.setResponseTime(System.currentTimeMillis());
        channelHandlerContext.channel().writeAndFlush(hurtMessage);
    }
}
