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


@Slf4j
@Configuration
public class MqServerStart {

    @Autowired
    private DefaultMessageCoder defaultMessageCoder;

    @Autowired
    private UnRegisterHandler unRegisterHandler;

    @Autowired
    private ClientRegisterMessageHandler clientRegisterMessageHandler;

    @Autowired
    private MyIdleStateHandler myIdleStateHandler;

    @Autowired
    private BrokerRegisterMessageHandler brokerRegisterMessageHandler;

    @Autowired
    private HeartMessageHandler heartMessageHandler;

    @Autowired
    private HeartBeatServerHandler heartBeatServerHandler;




    public void start() {
        try {
            new ServerBootstrap()
                    .group(new NioEventLoopGroup(), new NioEventLoopGroup())
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<NioSocketChannel>() {
                        @Override
                        protected void initChannel(NioSocketChannel nioSocketChannel) throws Exception {
                            nioSocketChannel.pipeline().addLast(new LengthFieldBasedFrameDecoder(1024*8,12,4,0,0));
                            nioSocketChannel.pipeline().addLast(new IdleStateHandler(10,0,0, TimeUnit.SECONDS));
                            nioSocketChannel.pipeline().addLast(heartBeatServerHandler);
                            nioSocketChannel.pipeline().addLast(defaultMessageCoder);
                            nioSocketChannel.pipeline().addLast(new TestMessageHandler());
                            nioSocketChannel.pipeline().addLast(unRegisterHandler);
                            nioSocketChannel.pipeline().addLast(clientRegisterMessageHandler);
                            nioSocketChannel.pipeline().addLast(myIdleStateHandler);
                            nioSocketChannel.pipeline().addLast(brokerRegisterMessageHandler);
                            nioSocketChannel.pipeline().addLast(heartMessageHandler);
                        }
                    })
                    .bind(18000)
                    .sync();
            log.info("mq server start success");
        }catch (Exception e){
            e.getStackTrace();
            log.info("mq server start fail");
        }


    }
}
