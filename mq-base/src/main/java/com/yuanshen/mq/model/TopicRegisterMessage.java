package com.yuanshen.mq.model;

import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.Data;

@Data
public class TopicRegisterMessage extends Message{

    private String topic;
    @Override
    public int getMessageType() {
        return MessageTypeEnum.TopicRegisterMessage.getMessageType();
    }
}
