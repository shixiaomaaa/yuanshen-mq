package com.yuanshen.mq.service;

import com.yuanshen.mq.model.*;
import io.netty.channel.Channel;

public interface TopicService {
    void registerTopic(Channel channel, TopicRegisterMessage topicRegisterMessage);

    void clientUnRegister(Channel channel);

    void saveMessage(Channel channel,String topic, Message message);

    void consumeMessage(Channel channel, ClientListenMessage clientListenMessage);

    void saveDelayWithAckMessage(Channel channel, String topic, DelayWithAckSendMessage delayWithAckSendMessage);

}
