package com.yuanshen.mq.model;


import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BrokerRegisterMessage extends Message{
    private String applicationName;

    @Override
    public int getMessageType() {
        return MessageTypeEnum.BrokerRegisterMessage.getMessageType();
    }
}
