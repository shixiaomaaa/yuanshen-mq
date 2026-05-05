package com.yuanshen.mq.model;

import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpeedLimitMessage extends Message{

    private Long speed;

    private String topic;
    private Object data;

    @Override
    public int getMessageType() {
        return MessageTypeEnum.SpeedLimitMessage.getMessageType();
    }
}
