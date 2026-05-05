package com.yuanshen.mq.model;


import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class NoMessageResponseMessage extends Message{
    @Override
    public int getMessageType() {
        return MessageTypeEnum.NoMessageResponseMessage.getMessageType();
    }
}
