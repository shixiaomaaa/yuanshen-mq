package com.yuanshen.mq.handle;


import com.yuanshen.mq.container.SequenceIdPromiseContainer;
import com.yuanshen.mq.model.AckSendResponseMessage;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.concurrent.Promise;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@ChannelHandler.Sharable
public class AckSendMessageResponseHandler extends SimpleChannelInboundHandler<AckSendResponseMessage> {


    @Autowired
    private SequenceIdPromiseContainer sequenceIdPromiseContainer;


    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, AckSendResponseMessage ackSendResponseMessage) throws Exception {
        //用sequenceId 将接受的结果放入，判断是否成功在ConsumeListenerContainer中已经做判断，无需再次判断

        Promise<Object> promise = sequenceIdPromiseContainer.remove(ackSendResponseMessage.getSequenceId());
        if(promise!=null)promise.setSuccess(ackSendResponseMessage);


    }
}
