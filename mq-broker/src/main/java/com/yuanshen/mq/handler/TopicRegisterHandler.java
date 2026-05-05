package com.yuanshen.mq.handler;


import com.yuanshen.mq.model.TopicRegisterMessage;
import com.yuanshen.mq.service.TopicService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@ChannelHandler.Sharable
public class TopicRegisterHandler extends SimpleChannelInboundHandler<TopicRegisterMessage> {
    @Autowired
    private TopicService topicService;



    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, TopicRegisterMessage topicRegisterMessage) throws Exception {
        topicService.registerTopic(channelHandlerContext.channel(),topicRegisterMessage);
    }
}
