package com.yuanshen.mq.handler;

import com.yuanshen.mq.model.SpeedLimitMessage;
import com.yuanshen.mq.service.TopicService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@ChannelHandler.Sharable
public class SpeedLimitMessageHandler extends SimpleChannelInboundHandler<SpeedLimitMessage> {
    @Autowired
    private TopicService topicService;



    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, SpeedLimitMessage speedLimitMessage) throws Exception {
        topicService.saveMessage(channelHandlerContext.channel(),speedLimitMessage.getTopic(),speedLimitMessage);
    }
}
