package com.yuanshen.mq.handle;

import com.yuanshen.mq.container.SequenceIdPromiseContainer;
import com.yuanshen.mq.model.NoMessageResponseMessage;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.concurrent.Promise;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
@ChannelHandler.Sharable
public class NoMessageResponseHandler extends SimpleChannelInboundHandler<NoMessageResponseMessage> {
    @Autowired
    private SequenceIdPromiseContainer sequenceIdPromiseContainer;

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, NoMessageResponseMessage noMessageResponseMessage) throws Exception {
        Promise<Object> promise = sequenceIdPromiseContainer.remove(noMessageResponseMessage.getSequenceId());
        if(promise!=null)promise.setSuccess(null);
    }
}
