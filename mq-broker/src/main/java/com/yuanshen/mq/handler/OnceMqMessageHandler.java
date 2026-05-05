package com.yuanshen.mq.handler;

import com.yuanshen.mq.model.OnceMqMessage;
import com.yuanshen.mq.service.TopicService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.concurrent.Promise;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;


@Component
@ChannelHandler.Sharable
@Slf4j
public class OnceMqMessageHandler extends SimpleChannelInboundHandler<OnceMqMessage> {


    @Autowired
    private TopicService topicService;

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, OnceMqMessage onceMqMessage) throws Exception {
        if(log.isDebugEnabled())log.debug("accept one message: {}",onceMqMessage.getData());
        topicService.saveMessage(channelHandlerContext.channel(),onceMqMessage.getTopic(),onceMqMessage);
    }
}
