package com.yuanshen.mq.model;


import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
public class ClientListenMessage extends Message{


    private String topic;


    @Override
    public int getMessageType() {
        return MessageTypeEnum.ClientListenMessage.getMessageType();
    }
}
