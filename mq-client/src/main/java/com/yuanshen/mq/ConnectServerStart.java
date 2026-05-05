package com.yuanshen.mq;

import com.yuanshen.mq.coder.DefaultMessageCoder;
import com.yuanshen.mq.handle.LoginResponseHandle;
import com.yuanshen.mq.handle.UnLineHandler;
import com.yuanshen.mq.hanlder.HeartBeatClientHandler;
import com.yuanshen.mq.hanlder.HeartMessageResponseHandler;
import com.yuanshen.mq.model.ClientRegisterServerMessage;
import com.yuanshen.mq.properties.MqServerProperties;
import com.yuanshen.mq.utils.IdWorkerUtil;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.util.concurrent.DefaultPromise;
import io.netty.util.concurrent.Promise;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;
import java.util.concurrent.TimeUnit;


@Slf4j
@Data
@Configuration
public class ConnectServerStart {
    @Autowired
    private MqServerProperties mqServerProperties;
    @Value("${spring.application.name:}")
    private String applicationName;


    @Autowired
    private DefaultMessageCoder defaultMessageCoder;

    @Autowired
    private LoginResponseHandle loginResponseHandle;

    @Autowired
    private UnLineHandler unLineHandler;

    @Autowired
    private HeartMessageResponseHandler heartMessageResponseHandler;

    @Autowired
    private HeartBeatClientHandler heartBeatClientHandler;

    private volatile Channel channel;

    private static NioEventLoopGroup loopGroup = new NioEventLoopGroup();

    public Channel start() {
        if(channel!=null && channel.isActive())return channel;
        synchronized (ConnectServerStart.class){
            if(channel!=null && channel.isActive())return channel;
            try {
                log.info("start to connect server");

                channel=new Bootstrap()
                        .group(loopGroup)
                        .channel(NioSocketChannel.class)
                        .handler(new ChannelInitializer<NioSocketChannel>() {
                            @Override
                            protected void initChannel(NioSocketChannel nioSocketChannel) throws Exception {
                                nioSocketChannel.pipeline().addLast(new LengthFieldBasedFrameDecoder(1024*8,12,4,0,0));
                                nioSocketChannel.pipeline().addLast(new IdleStateHandler(0,5,0,TimeUnit.SECONDS));
                                nioSocketChannel.pipeline().addLast(heartBeatClientHandler);
                                nioSocketChannel.pipeline().addLast(defaultMessageCoder);
                                nioSocketChannel.pipeline().addLast(loginResponseHandle);
                                nioSocketChannel.pipeline().addLast(unLineHandler);
                                nioSocketChannel.pipeline().addLast(heartMessageResponseHandler);
                            }
                        }).connect(mqServerProperties.getHost(),mqServerProperties.getPort()).sync().channel();

                ClientRegisterServerMessage clientRegisterServerMessage = new ClientRegisterServerMessage();
                if(applicationName==null || applicationName.isEmpty())applicationName="client_"+ UUID.randomUUID();
                clientRegisterServerMessage.setApplicationName(applicationName);
                long sequenceId = IdWorkerUtil.getInstance().nextId();
                clientRegisterServerMessage.setSequenceId(sequenceId);
                Promise<Object>promise=new DefaultPromise<>(channel.eventLoop());
                loginResponseHandle.putSequenceIdPromise(sequenceId,promise);
                channel.writeAndFlush(clientRegisterServerMessage);

                promise.await(5, TimeUnit.SECONDS);
                if(promise.isSuccess()){
                    log.info((String) promise.getNow());
                }else{
                    throw new IllegalStateException(promise.cause());
                }
            }catch (Exception e){
                e.getStackTrace();
                log.error("connect fail：{}",e.getMessage());
            }

        }
        return channel;


    }

    public void close() {
        if(channel!=null)channel.close().syncUninterruptibly();
        loopGroup.shutdownGracefully().syncUninterruptibly();
    }
}
