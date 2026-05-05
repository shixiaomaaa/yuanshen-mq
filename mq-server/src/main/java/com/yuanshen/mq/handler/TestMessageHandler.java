package com.yuanshen.mq.handler;

import com.yuanshen.mq.model.TestMessage;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@ChannelHandler.Sharable
public class TestMessageHandler extends SimpleChannelInboundHandler<TestMessage> {
    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, TestMessage testMessage) throws Exception {
        log.info("get message:{}",testMessage);
        System.out.println(testMessage.getContent());
    }
}
