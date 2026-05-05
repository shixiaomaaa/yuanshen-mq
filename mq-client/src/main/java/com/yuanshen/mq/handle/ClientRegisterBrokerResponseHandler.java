package com.yuanshen.mq.handle;


import com.yuanshen.mq.container.SequenceIdPromiseContainer;
import com.yuanshen.mq.model.ClientRegisterBrokerMessage;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.concurrent.Promise;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@ChannelHandler.Sharable
public class ClientRegisterBrokerResponseHandler extends SimpleChannelInboundHandler<ClientRegisterBrokerMessage> {


    @Autowired
    private SequenceIdPromiseContainer sequenceIdPromiseContainer;

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, ClientRegisterBrokerMessage clientRegisterBrokerMessage) throws Exception {
        Promise<Object> promise = sequenceIdPromiseContainer.remove(clientRegisterBrokerMessage.getSequenceId());
        if(promise!=null)promise.setSuccess("connect broker success");
    }
}
