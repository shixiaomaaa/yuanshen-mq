package com.yuanshen.mq.model;


import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@Slf4j
@AllArgsConstructor
@NoArgsConstructor

public class BrokerRegisterResponseMessage extends Message{
    private Throwable throwable;
    private int code;
    private String data;

    @Override
    public int getMessageType() {
        return MessageTypeEnum.BrokerRegisterResponseMessage.getMessageType();
    }
}
