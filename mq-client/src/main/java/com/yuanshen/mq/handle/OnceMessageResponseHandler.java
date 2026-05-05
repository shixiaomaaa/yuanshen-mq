package com.yuanshen.mq.handle;


import com.yuanshen.mq.container.SequenceIdPromiseContainer;
import com.yuanshen.mq.model.OnceMqMessage;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.concurrent.Promise;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
@ChannelHandler.Sharable
public class OnceMessageResponseHandler extends SimpleChannelInboundHandler<OnceMqMessage> {

    @Autowired
    private SequenceIdPromiseContainer sequenceIdPromiseContainer;

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, OnceMqMessage onceMqMessage) throws Exception {
        Promise<Object> promise = sequenceIdPromiseContainer.remove(onceMqMessage.getSequenceId());
        if(promise!=null) promise.setSuccess(onceMqMessage);
    }
}
