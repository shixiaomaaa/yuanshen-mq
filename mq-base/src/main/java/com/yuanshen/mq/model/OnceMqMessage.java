package com.yuanshen.mq.model;

import com.yuanshen.mq.enums.MessageTypeEnum;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class OnceMqMessage extends Message{
    private String topic;
    private Object data;


    @Override
    public int getMessageType() {
        return MessageTypeEnum.OnceSendMessage.getMessageType();
    }
}
