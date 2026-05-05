package com.yuanshen.mq.model;


import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HurtMessage extends Message{
    private Long sendTime;
    private Long responseTime;


    @Override
    public int getMessageType() {
        return MessageTypeEnum.HeartMessage.getMessageType();
    }
}
