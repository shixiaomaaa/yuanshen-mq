package com.yuanshen.mq.observer;

import com.yuanshen.mq.model.Message;
import io.netty.channel.Channel;

import java.util.function.Consumer;

public interface Subject {
    void addObserver(Observer observer,Channel channel);
    void addMessage(Message message);
    void notifyObserver();
}
