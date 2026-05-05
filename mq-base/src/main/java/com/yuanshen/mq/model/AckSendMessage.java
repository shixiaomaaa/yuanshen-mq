package com.yuanshen.mq.model;


import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AckSendMessage extends Message{
    private String topic;
    private Object data;
    private int retryCount;
    private int consumerTimeout;

    @Override
    public int getMessageType() {
        return MessageTypeEnum.ACKSendMessage.getMessageType();
    }
}
