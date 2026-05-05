package com.yuanshen.mq;


import com.yuanshen.mq.coder.DefaultMessageCoder;
import com.yuanshen.mq.handler.BrokerRegisterResponseHandler;
import com.yuanshen.mq.hanlder.HeartBeatClientHandler;
import com.yuanshen.mq.hanlder.HeartMessageResponseHandler;
import com.yuanshen.mq.properties.MqServerProperties;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;


@Data
@Slf4j
@Configuration
public class ConnectServerStart {

    @Autowired
    private MqServerProperties mqServerProperties;

    private volatile Channel channel;

    @Autowired
    private BrokerRegisterResponseHandler brokerRegisterResponseHandler;

    @Autowired
    private HeartMessageResponseHandler heartMessageResponseHandler;

    @Autowired
    private HeartBeatClientHandler heartBeatClientHandler;

    @Autowired
    private DefaultMessageCoder defaultMessageCoder;


    public Channel start(){
        if(channel!=null)return channel;
        synchronized (ConnectServerStart.class){
            if(channel!=null)return channel;
            NioEventLoopGroup loopGroup = new NioEventLoopGroup();
            try{
                channel=new Bootstrap()
                        .group(loopGroup)
                        .channel(NioSocketChannel.class)
                        .handler(new ChannelInitializer<NioSocketChannel>() {
                            @Override
                            protected void initChannel(NioSocketChannel nioSocketChannel) throws Exception {
                                nioSocketChannel.pipeline().addLast(new LengthFieldBasedFrameDecoder(1024*8,12,4,0,0));
                                nioSocketChannel.pipeline().addLast(defaultMessageCoder);
                                nioSocketChannel.pipeline().addLast(brokerRegisterResponseHandler);
                                //5秒写事件
                                nioSocketChannel.pipeline().addLast(new IdleStateHandler(0,5,0, TimeUnit.SECONDS));
                                nioSocketChannel.pipeline().addLast(heartBeatClientHandler);
                                nioSocketChannel.pipeline().addLast(heartMessageResponseHandler);
                            }
                        })
                        .connect(mqServerProperties.getHost(),mqServerProperties.getPort()).sync().channel();
            }catch (Exception e){
                log.error("connect server fail : {}",e.getMessage() );
                e.getStackTrace();
            }

        }
        return channel;
    }
}
