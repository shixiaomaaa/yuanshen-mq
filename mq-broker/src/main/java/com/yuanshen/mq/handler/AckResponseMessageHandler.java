package com.yuanshen.mq.handler;

import com.yuanshen.mq.container.SequenceIdPromiseContainer;
import com.yuanshen.mq.model.AckResponseMessage;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.concurrent.Promise;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
@ChannelHandler.Sharable
public class AckResponseMessageHandler extends SimpleChannelInboundHandler<AckResponseMessage> {
    @Autowired
    private SequenceIdPromiseContainer sequenceIdPromiseContainer;


    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, AckResponseMessage ackResponseMessage) throws Exception {
        Promise<Object> promise = sequenceIdPromiseContainer.remove(ackResponseMessage.getSequenceId());
        if(promise==null)return;
        if(ackResponseMessage.isAck()){
            promise.setSuccess(ackResponseMessage.getSequenceId()+" consumer success");
        }else{
            promise.setFailure(new RuntimeException(ackResponseMessage.getSequenceId()+" consumer fail"));
        }
    }
}
