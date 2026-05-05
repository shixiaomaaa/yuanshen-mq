package com.yuanshen.mq.model;

import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.Data;


@Data
public class MqSendAckMessage extends Message{
    @Override
    public int getMessageType() {
        return MessageTypeEnum.MqSendAckMessage.getMessageType();
    }
}
