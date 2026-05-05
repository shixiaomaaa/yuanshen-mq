package com.yuanshen.mq.model;

import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.Data;


@Data
public class TestMessage extends Message{
    private String content;



    @Override
    public int getMessageType() {
        return MessageTypeEnum.TestMessage.getMessageType();
    }
}
