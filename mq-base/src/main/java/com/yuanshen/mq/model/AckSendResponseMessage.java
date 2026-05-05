package com.yuanshen.mq.model;

import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AckSendResponseMessage extends Message{
    private Long ackSequenceId;
    private String topic;
    private Object data;




    @Override
    public int getMessageType() {
        return MessageTypeEnum.ACKSendResponseMessage.getMessageType();
    }
}
