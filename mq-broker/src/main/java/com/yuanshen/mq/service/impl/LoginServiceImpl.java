package com.yuanshen.mq.service.impl;

import com.yuanshen.mq.ConnectServerStart;
import com.yuanshen.mq.MqBrokerStart;
import com.yuanshen.mq.handler.BrokerRegisterResponseHandler;
import com.yuanshen.mq.model.BrokerRegisterMessage;
import com.yuanshen.mq.service.LoginService;
import com.yuanshen.mq.utils.IdWorkerUtil;
import io.netty.channel.Channel;
import io.netty.util.concurrent.DefaultPromise;
import io.netty.util.concurrent.Promise;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;


@Slf4j
@Service
public class LoginServiceImpl implements LoginService {
    @Value("${spring.application.name:}")
    private String applicationName;

    @Autowired
    ConnectServerStart connectServerStart;

    @Autowired
    BrokerRegisterResponseHandler brokerRegisterResponseHandler;

    @Autowired
    MqBrokerStart mqBrokerStart;



    @Override
    public void tryLoginAndOpenConnect() {
        //连接server
        Channel channel = connectServerStart.start();
        if(channel==null)throw new IllegalStateException("start error");

        //注册请求对象构建
        if(applicationName==null || applicationName.isEmpty())applicationName="broker_"+IdWorkerUtil.getInstance().createUUID();
        else if(!applicationName.startsWith("broker_"))throw new IllegalStateException("Application name must start with broker_");
        long sequenceId = IdWorkerUtil.getInstance().nextId();
        BrokerRegisterMessage registerMessage=new BrokerRegisterMessage(applicationName);
        registerMessage.setSequenceId(sequenceId);

        //获取promise容器
        DefaultPromise<Object>promise=new DefaultPromise<>(channel.eventLoop());
        brokerRegisterResponseHandler.putPromiseMap(sequenceId,promise);

        //发送注册请求
        channel.writeAndFlush(registerMessage);


        try {
            promise.await(5, TimeUnit.SECONDS);
            if(promise.isSuccess()){
                log.info((String) promise.getNow());
                //注册成功，启动broker本地容器

                mqBrokerStart.start();
            }
            else {
                log.error("connect server fail");
                throw new IllegalStateException(promise.cause().getMessage());
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }
}
