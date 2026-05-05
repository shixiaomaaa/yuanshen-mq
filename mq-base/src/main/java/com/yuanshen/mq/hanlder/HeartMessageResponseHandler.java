package com.yuanshen.mq.hanlder;

import com.yuanshen.mq.model.HurtMessage;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Component
@Slf4j
@ChannelHandler.Sharable
public class HeartMessageResponseHandler extends SimpleChannelInboundHandler<HurtMessage> {

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, HurtMessage hurtMessage) throws Exception {
        long millis = System.currentTimeMillis();
        log.trace("接受心跳响应数据：  发送时间戳：{}，接受时间戳：{}，响应时间戳：{}，总用时：{} ms",hurtMessage.getSendTime(),hurtMessage.getResponseTime(),millis,millis-hurtMessage.getSendTime());
    }
}
