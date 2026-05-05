package com.yuanshen.mq.properties;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Data
@ConfigurationProperties(prefix = "yuanshen.mq.broker")
public class MqBrokerProperties {
    private String host="localhost";
    private int port=19000;
}
