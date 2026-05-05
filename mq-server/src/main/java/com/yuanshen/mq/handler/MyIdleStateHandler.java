package com.yuanshen.mq.handler;

import com.yuanshen.mq.service.AuthService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.TooLongFrameException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.SocketException;


@Service
@Slf4j
@ChannelHandler.Sharable
public class MyIdleStateHandler extends ChannelInboundHandlerAdapter {
    @Autowired
    private AuthService authService;


    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        String name=authService.getNameByChannel(ctx.channel());
        if(cause instanceof SocketException){
            log.error("{} 强制断开连接",name);
        }else if (cause instanceof TooLongFrameException) {
            log.warn("{} 可能发送了长度字段攻击，ip：{}",name,ctx.channel().remoteAddress().toString());
        }else{
            log.error("{}发生异常：{}",name,cause.getMessage());

        }
        ctx.channel().close();
    }
}
