package com.yuanshen.mq.handler;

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

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        if(cause instanceof SocketException){
            log.error("有客户端强制断开连接");
        }else if (cause instanceof TooLongFrameException) {
            log.warn("可能发送了长度字段攻击，ip：{}",ctx.channel().remoteAddress().toString());
        }else{
            log.error("发生异常：{}",cause.getMessage());
        }
        ctx.channel().close();
    }


}
