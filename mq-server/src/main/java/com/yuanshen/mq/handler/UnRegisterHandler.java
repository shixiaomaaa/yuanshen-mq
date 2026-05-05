package com.yuanshen.mq.handler;

import com.yuanshen.mq.service.AuthService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
@ChannelHandler.Sharable
public class UnRegisterHandler extends ChannelInboundHandlerAdapter {
    @Autowired
    private AuthService authService;


    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {

        authService.tryUnRegister(ctx.channel());

        super.channelInactive(ctx);
    }
}
