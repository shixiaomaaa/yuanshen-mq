package com.yuanshen.mq.handle;

import com.yuanshen.mq.ConnectBrokerStart;
import com.yuanshen.mq.container.SequenceIdPromiseContainer;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;


@ChannelHandler.Sharable
@Component
public class UnLineHandler extends ChannelInboundHandlerAdapter {

    @Autowired
    private SequenceIdPromiseContainer sequenceIdPromiseContainer;

    @Autowired
    @Lazy
    private ConnectBrokerStart connectBrokerStart;



    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        sequenceIdPromiseContainer.clear();
        connectBrokerStart.unRegister();
        super.channelInactive(ctx);
    }
}
