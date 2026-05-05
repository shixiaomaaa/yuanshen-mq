package com.yuanshen.mq.coder;

import com.alibaba.fastjson.JSON;
import com.yuanshen.mq.enums.MessageTypeEnum;
import com.yuanshen.mq.factory.MessageFactory;
import com.yuanshen.mq.model.Message;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageCodec;
import io.netty.handler.codec.MessageToMessageCodec;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.validation.DefaultMessageCodesResolver;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;


@Slf4j
@Component
@ChannelHandler.Sharable
public class DefaultMessageCoder extends MessageToMessageCodec<ByteBuf, Message> {


    @Value("${mq.serializable:1}")
    private int serializable;

    @Override
    protected void encode(ChannelHandlerContext channelHandlerContext, Message message, List<Object> out) throws Exception {
        ByteBuf byteBuf = channelHandlerContext.alloc().buffer();
        //保留值
        byteBuf.writeByte(1);
        //魔术
        byteBuf.writeInt(message.getMagic());
        //版本号
        byteBuf.writeByte(message.getVersion());
        //序列号算法
        byteBuf.writeByte(serializable);
        //消息类型
        byteBuf.writeByte(message.getMessageType());
        //请求编号
        byteBuf.writeInt(4);
        //长度和内容

        if (1 == serializable) {
            String jsonString = JSON.toJSONString(message);
            byteBuf.writeInt(jsonString.getBytes().length);
            byteBuf.writeBytes(jsonString.getBytes(Charset.defaultCharset()));
            if (message.getMessageType() != MessageTypeEnum.ClientListenMessage.getMessageType() && message.getMessageType() != MessageTypeEnum.NoMessageResponseMessage.getMessageType() && message.getMessageType()!= MessageTypeEnum.ClientListenResponseMessage.getMessageType() && message.getMessageType()!=MessageTypeEnum.HeartMessage.getMessageType())
                if (log.isTraceEnabled()) log.trace("发送数据：长度{} 数据{}", jsonString.getBytes().length, jsonString);
        }

        out.add(byteBuf);
    }

    @Override
    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {

        //保留值
        byteBuf.readByte();
        //魔术
        int magic = byteBuf.readInt();
        if(magic!=1000) channelHandlerContext.close();
        //版本号
        byte version = byteBuf.readByte();
        //序列化算法
        byte serial = byteBuf.readByte();
        //消息类型
        byte messageType = byteBuf.readByte();

        //请求编号
        int requestId = byteBuf.readInt();
        //长度和内容

        int len = byteBuf.readInt();

        byte[] b = new byte[len];

        byteBuf.readBytes(b, 0, len);
        String jsonString = new String(b, Charset.defaultCharset());
        if (messageType != MessageTypeEnum.NoMessageResponseMessage.getMessageType() && messageType != MessageTypeEnum.ClientListenMessage.getMessageType() && messageType!=MessageTypeEnum.HeartMessage.getMessageType()&& messageType!= MessageTypeEnum.ClientListenResponseMessage.getMessageType())
            if (log.isTraceEnabled()) log.trace("接受数据：" +
                    "魔术：{}" +
                    "版本号：{}" +
                    "序列化算法：{}" +
                    "消息类型：{}" +
                    "请求编号：{}" +
                    "长度：{}" +
                    "数据：{}", magic, version, serial, messageType, requestId, len, jsonString);
        Message message = (Message) JSON.parseObject(jsonString, MessageFactory.getClass(messageType));
        list.add(message);
    }

}
