package com.yuanshen.mq.utils;


import com.alibaba.fastjson.JSON;
import com.yuanshen.mq.ConnectBrokerStart;
import com.yuanshen.mq.container.SequenceIdPromiseContainer;
import com.yuanshen.mq.exception.AckResponseException;
import com.yuanshen.mq.exception.SendMessageException;
import com.yuanshen.mq.model.*;
import com.yuanshen.mq.properties.MqClientProperties;
import io.netty.channel.Channel;
import io.netty.util.concurrent.DefaultPromise;
import io.netty.util.concurrent.Promise;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class YuanShenMqClientUtilImpl implements YuanShenMqClientUtil {
    @Autowired
    private ConnectBrokerStart connectBrokerStart;

    @Autowired
    private MqClientProperties mqClientProperties;

    @Autowired
    private SequenceIdPromiseContainer sequenceIdPromiseContainer;


    public void sendOnceMessage(String topic,Object data){
        Channel channel = getChannel(topic, data);
        OnceMqMessage onceMqMessage=new OnceMqMessage(topic,JSON.toJSONString(data));
        channel.writeAndFlush(onceMqMessage);
    }

    @Override
    public void sendAckMessage(String topic, Object data) {
        sendAckMessagePreparation(topic,data,null,false);
    }

    @Override
    public void sendDelayWithAckMessage(String topic, Object data, Long delayTime) {
        sendDelayMessagePreparation(topic,data,delayTime,null,false);
    }


    public void sendAckMessageByAsync(String topic,Object data,YuanShenAsyncMessageListen yuanShenAsyncMessageListen){
        sendAckMessagePreparation(topic, data, yuanShenAsyncMessageListen,true);

    }

    private void sendAckMessagePreparation(String topic, Object data, YuanShenAsyncMessageListen yuanShenAsyncMessageListen,boolean async) {
        Channel channel = getChannel(topic, data);
        AckSendMessage ackSendMessage = new AckSendMessage(topic, data, mqClientProperties.getAckMessageConsumerRetryCount(), mqClientProperties.getAckMessageConsumerTimeout());
        int retryCount = mqClientProperties.getAckMessageProducerRetryCount();
        if(async)tryToSendAckMessageAsync(ackSendMessage, channel,retryCount, yuanShenAsyncMessageListen);
        else tryToSendAckMessage(ackSendMessage, retryCount);
    }

    private void tryToSendAckMessage(AckSendMessage ackSendMessage, int retryCount) {
        //构建消息体
        while(retryCount>=0){
            Channel channel = connectBrokerStart.start();
            long sequenceId = IdWorkerUtil.getInstance().nextId();
            ackSendMessage.setSequenceId(sequenceId);
            Promise<Object>promise=new DefaultPromise<>(channel.eventLoop());
            Object data = ackSendMessage.getData();
            ackSendMessage.setData(JSON.toJSONString(data));
            log.debug("{} start to push message", data);

            //发送消息
            sequenceIdPromiseContainer.put(sequenceId,promise);
            channel.writeAndFlush(ackSendMessage);

            try {
                promise.await(mqClientProperties.getAckMessageProducerTimeOut(),TimeUnit.MILLISECONDS);
                if(promise.isSuccess()){
                    log.debug("{} push success", data);
                    return;
                }else{
                    log.warn("{} push fail,retryCount:{}",data,retryCount);
                    retryCount--;
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }finally {
                sequenceIdPromiseContainer.remove(sequenceId);
            }
        }
        throw new AckResponseException("ack response fail, over max retry count");

    }

    private void tryToSendAckMessageAsync( AckSendMessage ackSendMessage, Channel channel,int retryCount,YuanShenAsyncMessageListen yuanShenAsyncMessageListen) {
        //构建消息体
        long sequenceId = IdWorkerUtil.getInstance().nextId();
        ackSendMessage.setSequenceId(sequenceId);
        Promise<Object>promise=new DefaultPromise<>(channel.eventLoop());
        Object data = ackSendMessage.getData();
        ackSendMessage.setData(JSON.toJSONString(data));
        log.debug("{} start to push message", data);

        //发送消息
        sequenceIdPromiseContainer.put(sequenceId,promise);
        channel.writeAndFlush(ackSendMessage);

        //添加超时时间
        channel.eventLoop().schedule(()->{
            if(!promise.isDone()){
                promise.setFailure(new RuntimeException("timeout"));
            }
        },mqClientProperties.getAckMessageProducerTimeOut(),TimeUnit.MILLISECONDS);


        promise.addListener(future->{
            sequenceIdPromiseContainer.remove(sequenceId);
            if(future.isSuccess()){
                log.debug("{} push success", data);
                if(yuanShenAsyncMessageListen!=null)yuanShenAsyncMessageListen.onSuccess(data);
            }else{
                //失败重新发送
                log.warn("{} push fail,retryCount:{}",data,retryCount);
                if(retryCount>0){
                    channel.eventLoop().schedule(
                            ()-> tryToSendAckMessageAsync(ackSendMessage,connectBrokerStart.start(),retryCount-1,yuanShenAsyncMessageListen),
                            mqClientProperties.getAckMessageProducerRetryTime()
                            ,TimeUnit.MILLISECONDS
                    );
                }else{
                    log.error(data+" push fail,out of retryCount");
                    if(yuanShenAsyncMessageListen!=null)yuanShenAsyncMessageListen.onFail(data);
                }

            }
        });
    }

    @Override
    public void sendDelayWithAckMessageByAsync(String topic, Object data, Long delayTime, YuanShenAsyncMessageListen yuanShenAsyncMessageListen) {
        sendDelayMessagePreparation(topic, data, delayTime, yuanShenAsyncMessageListen,true);
    }

    @Override
    public void sendSpeedLimitMessage(String topic, Object data, Long speed) {
        Channel channel = getChannel(topic, data);
        if(speed==null)speed=100L;
        SpeedLimitMessage speedLimitMessage=new SpeedLimitMessage();
        speedLimitMessage.setSpeed(speed);
        speedLimitMessage.setTopic(topic);
        speedLimitMessage.setData(JSON.toJSONString(data));
        channel.writeAndFlush(speedLimitMessage);
    }

    private void sendDelayMessagePreparation(String topic, Object data, Long delayTime, YuanShenAsyncMessageListen yuanShenAsyncMessageListen,boolean async) {
        if(delayTime ==null || delayTime <0)throw new SendMessageException("delayTime can not be null and must be non-negative");
        Channel channel = getChannel(topic, data);
        DelayWithAckSendMessage delayWithAckSendMessage=new DelayWithAckSendMessage();
        delayWithAckSendMessage.setTime(delayTime);
        delayWithAckSendMessage.setData(data);
        delayWithAckSendMessage.setTopic(topic);
        delayWithAckSendMessage.setRetryCount(mqClientProperties.getAckMessageConsumerRetryCount());
        delayWithAckSendMessage.setConsumerTimeout(mqClientProperties.getAckMessageProducerTimeOut());
        int retryCount = mqClientProperties.getAckMessageProducerRetryCount();
        if(async)tryToSendAckMessageAsync(delayWithAckSendMessage,channel,retryCount, yuanShenAsyncMessageListen);
        else tryToSendAckMessage(delayWithAckSendMessage, retryCount);
    }


    private Channel getChannel(String topic, Object data) {
        Channel channel = connectBrokerStart.start();
        if(topic ==null || topic.isEmpty() || data ==null)throw new SendMessageException("topic or data can not be null");
        if(channel==null)throw new SendMessageException("connect broker or server fail");
        return channel;
    }



}
