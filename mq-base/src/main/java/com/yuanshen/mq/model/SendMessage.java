package com.yuanshen.mq.model;

import com.yuanshen.mq.enums.MessageTypeEnum;

public class SendMessage extends Message{
    @Override
    public int getMessageType() {
        return MessageTypeEnum.SendMessage.getMessageType();
    }
}
