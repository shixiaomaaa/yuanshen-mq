package com.yuanshen.mq.model;

import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.Data;


@Data
public class ClientRegisterServerResponseMessage extends Message{
    private Integer code;
    private Object data;
    private Throwable throwable;
    private Integer concurrentApplicationNameNumber;
    private String applicationName;
    private Integer totalConnectNumber;



    @Override
    public int getMessageType() {
        return MessageTypeEnum.ClientRegisterServerResponseMessage.getMessageType();
    }

}
