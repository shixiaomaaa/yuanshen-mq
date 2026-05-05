package com.yuanshen.mq.service.impl;


import com.yuanshen.mq.exception.LoginException;
import com.yuanshen.mq.model.BrokerRegisterMessage;
import com.yuanshen.mq.model.BrokerRegisterResponseMessage;
import com.yuanshen.mq.model.ClientRegisterServerResponseMessage;
import com.yuanshen.mq.model.ClientRegisterServerMessage;
import com.yuanshen.mq.service.AuthService;
import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final ConcurrentHashMap<Channel, String> clientChannelNameMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, HashSet<Channel>> clientNameChannelMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Channel> brokerNameChannelMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Channel, String> brokerChannelNameMap = new ConcurrentHashMap<>();

    @Override
    public void tryClientRegister(ClientRegisterServerMessage clientRegisterServerMessage, Channel channel) {
        String name = clientRegisterServerMessage.getApplicationName();
        ClientRegisterServerResponseMessage clientRegisterServerResponseMessage = new ClientRegisterServerResponseMessage();
        clientRegisterServerResponseMessage.setSequenceId(clientRegisterServerMessage.getSequenceId());
        if (name == null) {
            clientRegisterServerResponseMessage.setCode(500);
            clientRegisterServerResponseMessage.setThrowable(new LoginException("ApplicationName not be null,please set Spring.Application.Name first"));
            channel.writeAndFlush(clientRegisterServerResponseMessage);
            channel.close();
        } else {
            clientChannelNameMap.put(channel, name);
            clientNameChannelMap.putIfAbsent(name, new HashSet<>());
            clientNameChannelMap.get(name).add(channel);
            clientRegisterServerResponseMessage.setCode(200);
            clientRegisterServerResponseMessage.setData(name + " login service success");
            clientRegisterServerResponseMessage.setApplicationName(name);
            clientRegisterServerResponseMessage.setConcurrentApplicationNameNumber(clientNameChannelMap.get(name).size());
            clientRegisterServerResponseMessage.setTotalConnectNumber(clientChannelNameMap.size());
            log.info("{} connect success", name);
            channel.writeAndFlush(clientRegisterServerResponseMessage);
        }

    }

    @Override
    public void tryUnRegister(Channel channel) {
        String name = clientChannelNameMap.get(channel);
        if (name == null) {
            name=brokerChannelNameMap.get(channel);
            if(name!=null){
                brokerNameChannelMap.remove(name);
                brokerChannelNameMap.remove(channel);
            }
        }else{
            clientChannelNameMap.remove(channel);
            HashSet<Channel> channels = clientNameChannelMap.get(name);
            channels.remove(channel);
            if (channels.isEmpty()) clientNameChannelMap.remove(name);
        }
        log.info("{}下线了", name);

    }

    @Override
    public String getNameByChannel(Channel channel) {
        return clientChannelNameMap.getOrDefault(channel, "unknow");
    }

    @Override
    public void tryBrokerRegister(Channel channel, BrokerRegisterMessage brokerRegisterMessage) {
        Channel channel1 = brokerNameChannelMap.putIfAbsent(brokerRegisterMessage.getApplicationName(), channel);
        BrokerRegisterResponseMessage brokerRegisterResponseMessage = new BrokerRegisterResponseMessage();
        brokerRegisterResponseMessage.setSequenceId(brokerRegisterMessage.getSequenceId());
        if (channel1 != null) {
            brokerRegisterResponseMessage.setCode(500);
            brokerRegisterResponseMessage.setThrowable(new RuntimeException("application is exist"));
        }else{
            brokerNameChannelMap.put(brokerRegisterMessage.getApplicationName(),channel);
            brokerRegisterResponseMessage.setCode(200);
            brokerRegisterResponseMessage.setData("connect server success");
        }
        channel.writeAndFlush(brokerRegisterResponseMessage);
    }
}
