package com.yuanshen.mq.properties;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Data
@ConfigurationProperties(prefix = "yuanshen.mq.server")
public class MqServerProperties {
    private String host="localhost";
    private int port=18000;
}
