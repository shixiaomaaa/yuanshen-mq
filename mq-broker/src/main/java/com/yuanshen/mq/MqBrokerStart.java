package com.yuanshen.mq;


import com.yuanshen.mq.coder.DefaultMessageCoder;
import com.yuanshen.mq.handler.*;
import com.yuanshen.mq.hanlder.HeartBeatServerHandler;
import com.yuanshen.mq.hanlder.HeartMessageHandler;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@Slf4j
public class MqBrokerStart {


    @Autowired
    private DefaultMessageCoder defaultMessageCoder;

    @Autowired
    private TopicRegisterHandler topicRegisterHandler;
    @Autowired
    private MyIdleStateHandler myIdleStateHandler;
    @Autowired
    private OnceMqMessageHandler onceMqMessageHandler;

    @Autowired
    private AckMqMessageHandler ackMqMessageHandler;

    @Autowired
    private BrokerRegisterResponseHandler brokerRegisterResponseHandler;
    @Autowired
    private ClientListenHandler clientListenHandler;

    @Autowired
    private AckResponseMessageHandler ackResponseMessageHandler;

    @Autowired
    private ClientRegisterBrokerHandler clientRegisterBrokerHandler;

    @Autowired
    private HeartMessageHandler heartMessageHandler;

    @Autowired
    private HeartBeatServerHandler heartBeatServerHandler;

    @Autowired
    private SpeedLimitMessageHandler speedLimitMessageHandler;

    public void start() {
        try {
            new ServerBootstrap()
                    .group(new NioEventLoopGroup(), new NioEventLoopGroup())
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<NioSocketChannel>() {
                        @Override
                        protected void initChannel(NioSocketChannel nioSocketChannel) throws Exception {
                            nioSocketChannel.pipeline().addLast(new LengthFieldBasedFrameDecoder(1024*8,12,4,0,0));
                            //5秒写超时事件
                            nioSocketChannel.pipeline().addLast(new IdleStateHandler(10,0,0, TimeUnit.SECONDS));
                            nioSocketChannel.pipeline().addLast(defaultMessageCoder);
                            nioSocketChannel.pipeline().addLast(heartBeatServerHandler);
                            nioSocketChannel.pipeline().addLast(topicRegisterHandler);
                            nioSocketChannel.pipeline().addLast(myIdleStateHandler);
                            nioSocketChannel.pipeline().addLast(speedLimitMessageHandler);
                            nioSocketChannel.pipeline().addLast(ackMqMessageHandler);
                            nioSocketChannel.pipeline().addLast(onceMqMessageHandler);
                            nioSocketChannel.pipeline().addLast(brokerRegisterResponseHandler);
                            nioSocketChannel.pipeline().addLast(clientListenHandler);
                            nioSocketChannel.pipeline().addLast(ackResponseMessageHandler);
                            nioSocketChannel.pipeline().addLast(clientRegisterBrokerHandler);
                            nioSocketChannel.pipeline().addLast(heartMessageHandler);

                        }
                    })
                    .bind(19000)
                    .sync();
            log.info("broker start success");
        }catch (Exception e){
            e.getStackTrace();
            log.info("broker start fail");
        }


    }
}
