package com.yuanshen.mq.observer;

import com.yuanshen.mq.model.Message;
import io.netty.channel.Channel;

import java.util.function.Consumer;

public interface Observer {
    boolean onMessage(Message message);
    void setChannel(Channel channel);
    Channel getChannel();
    Long getSequenceId();

    void sendNoMessageResponseMessage();
}
