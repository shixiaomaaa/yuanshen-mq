package com.yuanshen.mq.model;

import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.Data;


/**
 * 仅用于启动时的二次握手
 */
@Data
public class ClientRegisterBrokerMessage extends Message{
    @Override
    public int getMessageType() {
        return MessageTypeEnum.ClientRegisterBrokerMessage.getMessageType();
    }
}
