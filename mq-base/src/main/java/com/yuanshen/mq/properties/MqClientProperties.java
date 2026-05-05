package com.yuanshen.mq.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component("mqClientProperties")
@Data
@ConfigurationProperties(prefix = "yuanshen.mq.client")
public class MqClientProperties {


    /**
     * ack消息的生产者重试间隔，单位毫秒
     */
    private int ackMessageProducerRetryTime=1000;


    /**
     * ack消息的生产者重试次数
     */
    private int ackMessageProducerRetryCount=3;

    /**
     * ack消息的生产者超时时间，单位毫秒
     */

    private int ackMessageProducerTimeOut=1000;

    /**
     * ack消息的消费者者重试次数
     * -1为无限次重试
     */

    private int ackMessageConsumerRetryCount=-1;

    /**
     * ack消息的消费者超时时间，单位毫秒
     */

    private int ackMessageConsumerTimeout=1000;

    /**
     * ack消息的生产者重试间隔，单位毫秒
     */

    private int ackMessageConsumerRetryTime=100;
}
