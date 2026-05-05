package com.test.listen;


import com.test.model.People;
import com.yuanshen.mq.annotation.YuanShenMqConsume;
import com.yuanshen.mq.listener.YuanShenMqListener;

@YuanShenMqConsume(topicName = "onceMessage2")
public class OnceMessageListen2 extends YuanShenMqListener<People> {
    @Override
    public void onMessage(People people) {
        System.out.println(people.getAge());
    }
}
