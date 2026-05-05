package com.yuanshen.mq.handler;


import com.yuanshen.mq.model.AckResponseMessage;
import com.yuanshen.mq.model.AckSendMessage;
import com.yuanshen.mq.model.DelayWithAckSendMessage;
import com.yuanshen.mq.service.TopicService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
@ChannelHandler.Sharable
@Slf4j
public class AckMqMessageHandler extends SimpleChannelInboundHandler<AckSendMessage> {
    @Autowired
    private TopicService topicService;


    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, AckSendMessage ackSendMessage) throws Exception {
        if(log.isDebugEnabled())log.debug("accept one message: {}",ackSendMessage.getData());
        if(ackSendMessage instanceof DelayWithAckSendMessage delayWithAckSendMessage){
            topicService.saveDelayWithAckMessage(channelHandlerContext.channel(),ackSendMessage.getTopic(),delayWithAckSendMessage);
        }else{
            topicService.saveMessage(channelHandlerContext.channel(), ackSendMessage.getTopic(), ackSendMessage);
        }

        AckResponseMessage ackResponseMessage=new AckResponseMessage();
        ackResponseMessage.setSequenceId(ackSendMessage.getSequenceId());
        channelHandlerContext.channel().writeAndFlush(ackResponseMessage);

    }
}
