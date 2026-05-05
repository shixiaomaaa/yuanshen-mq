package com.test.listen;


import com.test.model.People;
import com.yuanshen.mq.annotation.YuanShenMqConsume;
import com.yuanshen.mq.listener.YuanShenMqListener;

import java.util.concurrent.atomic.AtomicInteger;

@YuanShenMqConsume(topicName = "ackMessage")
public class AckMessageListen extends YuanShenMqListener<People> {
    @Override
    public void onMessage(People people) {
        System.out.println(people.getAge());
    }
}
