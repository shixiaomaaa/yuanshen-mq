package com.yuanshen.mq.model;


import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.Data;

@Data
public class ClientRegisterServerMessage extends Message{

    private String applicationName;



    @Override
    public int getMessageType() {
        return MessageTypeEnum.ClientRegisterServerMessage.getMessageType();
    }
}
