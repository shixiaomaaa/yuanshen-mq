package com.yuanshen.mq.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
 * 指定当前类为原神mq的消费者类
 * <br>请继承YuanShenMqListener，来监听消息的接受事件
 */
@Component
@Retention(RetentionPolicy.RUNTIME)
public @interface YuanShenMqConsume {
    String topicName();
}
