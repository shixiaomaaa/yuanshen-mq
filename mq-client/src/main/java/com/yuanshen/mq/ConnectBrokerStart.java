package com.yuanshen.mq;


import com.yuanshen.mq.coder.DefaultMessageCoder;
import com.yuanshen.mq.container.SequenceIdPromiseContainer;
import com.yuanshen.mq.handle.*;
import com.yuanshen.mq.hanlder.HeartBeatClientHandler;
import com.yuanshen.mq.hanlder.HeartMessageResponseHandler;
import com.yuanshen.mq.model.ClientRegisterBrokerMessage;
import com.yuanshen.mq.model.TopicRegisterMessage;
import com.yuanshen.mq.properties.MqBrokerProperties;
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
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.TimeUnit;

@Data
@Slf4j
@Component

public class ConnectBrokerStart {
    @Autowired
    private MqBrokerProperties properties;

    @Autowired
    private DefaultMessageCoder defaultMessageCoder;

    @Autowired
    private LoginResponseHandle loginResponseHandle;

    @Autowired
    private TopicRegisterResponseHandler topicRegisterResponseHandler;

    @Autowired
    private OnceMessageResponseHandler onceMessageResponseHandler;

    @Autowired
    private NoMessageResponseHandler noMessageResponseHandler;

    @Autowired
    private AckResponseHandle ackResponseHandle;

    @Autowired
    private AckSendMessageResponseHandler ackSendMessageResponseHandler;

    @Autowired
    private ConnectServerStart connectServerStart;

    @Autowired
    private UnLineHandler unLineHandler;

    @Autowired
    private ClientRegisterBrokerResponseHandler clientRegisterBrokerResponseHandler;

    @Autowired
    private SequenceIdPromiseContainer sequenceIdPromiseContainer;

    @Autowired
    private HeartMessageResponseHandler heartMessageResponseHandler;

    @Autowired
    private HeartBeatClientHandler heartBeatClientHandler;

    private volatile Channel channel;
    private static NioEventLoopGroup loopGroup = new NioEventLoopGroup();


    private volatile Set<String>registerTopic=new ConcurrentSkipListSet<>();


    public void registerTopic(String topic){
        if(!registerTopic.contains(topic)){

            sendRegisterMessage(start(),topic);
        }
    }

    public void unRegister(){
        registerTopic.clear();
    }

    public Channel start() {
        Channel channel1 = connectServerStart.start();
        if(channel1==null)return null;
        if(channel!=null && channel.isActive())return channel;
        synchronized (ConnectServerStart.class){
            if(channel!=null && channel.isActive())return channel;
            try {
                log.info("start to connect broker");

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
                                nioSocketChannel.pipeline().addLast(topicRegisterResponseHandler);
                                nioSocketChannel.pipeline().addLast(onceMessageResponseHandler);
                                nioSocketChannel.pipeline().addLast(noMessageResponseHandler);
                                nioSocketChannel.pipeline().addLast(ackResponseHandle);
                                nioSocketChannel.pipeline().addLast(ackSendMessageResponseHandler);
                                nioSocketChannel.pipeline().addLast(unLineHandler);
                                nioSocketChannel.pipeline().addLast(clientRegisterBrokerResponseHandler);
                                nioSocketChannel.pipeline().addLast(heartMessageResponseHandler);
                            }
                        }).connect(properties.getHost(),properties.getPort()).sync().channel();


                ClientRegisterBrokerMessage clientRegisterBrokerMessage=new ClientRegisterBrokerMessage();
                long sequenceId = IdWorkerUtil.getInstance().nextId();
                clientRegisterBrokerMessage.setSequenceId(sequenceId);
                Promise<Object>promise=new DefaultPromise<>(channel.eventLoop());
                sequenceIdPromiseContainer.put(sequenceId,promise);
                channel.writeAndFlush(clientRegisterBrokerMessage);
                promise.await(5,TimeUnit.SECONDS);
                if(promise.isSuccess()){
                    log.info((String) promise.getNow());
                }else{
                    throw new RuntimeException("timeout");
                }
            }catch (Exception e){
                log.error("connect fail：{}",e.getMessage());

            }

        }
        return channel;


    }
    private void sendRegisterMessage(Channel channel,String topic) {
        try {
            TopicRegisterMessage topicRegisterMessage = new TopicRegisterMessage();
            topicRegisterMessage.setTopic(topic);
            long uuid = IdWorkerUtil.getInstance().nextId();
            topicRegisterMessage.setSequenceId(uuid);
            Promise<Object> promise = new DefaultPromise<>(channel.eventLoop());
            topicRegisterResponseHandler.put(uuid, promise);
            channel.writeAndFlush(topicRegisterMessage);

            promise.await(5, TimeUnit.SECONDS);
            if (promise.isSuccess()) {
                registerTopic.add(topic);
                log.info((String) promise.getNow());
            } else {
                if (promise.cause() == null) throw new IllegalStateException("get register response timeout");
                throw new IllegalStateException(promise.cause().getMessage());
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }
}
