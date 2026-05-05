package com.test.listen;


import com.test.model.People;
import com.yuanshen.mq.annotation.YuanShenMqConsume;
import com.yuanshen.mq.listener.YuanShenMqListener;

@YuanShenMqConsume(topicName = "delayAckMessage")
public class DelayAckMessageListen extends YuanShenMqListener<People> {
    @Override
    public void onMessage(People people) {
        System.out.println(people.getAge());
    }
}
