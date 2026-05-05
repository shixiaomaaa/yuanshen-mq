package com.yuanshen.mq.service;

import com.yuanshen.mq.model.BrokerRegisterMessage;
import com.yuanshen.mq.model.ClientRegisterServerMessage;
import io.netty.channel.Channel;

public interface AuthService {

    void tryClientRegister(ClientRegisterServerMessage clientRegisterServerMessage, Channel channel);

    void tryUnRegister(Channel channel);

    String getNameByChannel(Channel channel);

    void tryBrokerRegister(Channel channel, BrokerRegisterMessage brokerRegisterMessage);
}
