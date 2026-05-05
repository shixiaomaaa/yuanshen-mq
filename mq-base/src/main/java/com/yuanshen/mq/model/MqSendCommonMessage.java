package com.yuanshen.mq.model;

import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.Data;

@Data
public class MqSendCommonMessage extends Message{
    @Override
    public int getMessageType() {
        return MessageTypeEnum.MqSendCommonMessage.getMessageType();
    }
}
