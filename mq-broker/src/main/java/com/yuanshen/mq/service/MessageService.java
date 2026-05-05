package com.yuanshen.mq.service;

import com.yuanshen.mq.model.Message;
import io.netty.channel.Channel;


public interface MessageService {


    public boolean execute(Message message, Channel channel);
}
