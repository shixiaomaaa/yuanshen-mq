package com.yuanshen.mq.hanlder;

import com.yuanshen.mq.model.HurtMessage;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import org.springframework.stereotype.Component;


@Component
@ChannelHandler.Sharable
public class HeartBeatClientHandler extends ChannelInboundHandlerAdapter {
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent event) {
            if (event.state() == IdleState.WRITER_IDLE) {
                HurtMessage hurtMessage = new HurtMessage();
                hurtMessage.setSendTime(System.currentTimeMillis());
                ctx.channel().writeAndFlush(hurtMessage);
            }
        }else{
            super.userEventTriggered(ctx,evt);
        }
    }
}
