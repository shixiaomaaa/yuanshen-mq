package com.yuanshen.mq.service.impl;

import com.yuanshen.mq.model.*;
import com.yuanshen.mq.observer.ObserverImpl;
import com.yuanshen.mq.observer.Subject;
import com.yuanshen.mq.observer.SubjectImpl;
import com.yuanshen.mq.service.TopicService;
import io.netty.channel.Channel;
import io.netty.util.concurrent.Promise;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class TopicServiceImpl implements TopicService {
    private ConcurrentHashMap<String, Set<Channel>> topicChannelMap=new ConcurrentHashMap<>();
    private ConcurrentHashMap<Channel,Set<String>> channelTopicMap=new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, Subject> topicSubjectMap=new ConcurrentHashMap<>();
    @Override
    public void registerTopic(Channel channel, TopicRegisterMessage topicRegisterMessage) {
        String topic = topicRegisterMessage.getTopic();
        topicChannelMap.computeIfAbsent(topic, k -> new HashSet<>()).add(channel);
        channelTopicMap.computeIfAbsent(channel, k -> new HashSet<>()).add(topic);
        TopicRegisterResponseMessage topicRegisterResponseMessage = new TopicRegisterResponseMessage();
        topicRegisterResponseMessage.setCode(200);
        topicRegisterResponseMessage.setSequenceId(topicRegisterMessage.getSequenceId());
        topicRegisterResponseMessage.setData("topic: "+ topic +" registered with broker successful");
        topicRegisterResponseMessage.setTopicRegisterClientNumber(topicChannelMap.get(topic).size());
        channel.writeAndFlush(topicRegisterResponseMessage);
    }

    @Override
    public void clientUnRegister(Channel channel) {
        Set<String> topicSet = channelTopicMap.remove(channel);
        topicSet.forEach(topic->{
            topicChannelMap.get(topic).remove(channel);
        });
    }

    @Override
    public void saveMessage(Channel channel,String topic, Message message) {
        topicSubjectMap.computeIfAbsent(topic,k->new SubjectImpl()).addMessage(message);
    }

    @Override
    public void consumeMessage(Channel channel, ClientListenMessage clientListenMessage) {
        String topic = clientListenMessage.getTopic();
        //存在当前channel与topic绑定关系
        if(channelTopicMap.containsKey(channel) && channelTopicMap.get(channel).contains(topic)){
            topicSubjectMap.computeIfAbsent(topic,k->new SubjectImpl()).addObserver(new ObserverImpl(channel, clientListenMessage.getSequenceId()),channel);
        }
    }

    @Override
    public void saveDelayWithAckMessage(Channel channel, String topic, DelayWithAckSendMessage delayWithAckSendMessage) {
        channel.eventLoop().schedule(()->{
            saveMessage(channel,topic, delayWithAckSendMessage);
        },delayWithAckSendMessage.getTime(), TimeUnit.MILLISECONDS);
    }




}
