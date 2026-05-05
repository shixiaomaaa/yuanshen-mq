package com.yuanshen.mq.model;


import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.Data;

@Data
public class AckResponseMessage extends Message{
    private boolean ack;


    @Override
    public int getMessageType() {
        return MessageTypeEnum.AckResponseMessage.getMessageType();
    }
}
