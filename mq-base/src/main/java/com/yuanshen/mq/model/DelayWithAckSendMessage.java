package com.yuanshen.mq.model;

import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class DelayWithAckSendMessage extends AckSendMessage{
    private Long time;

    @Override
    public int getMessageType() {
        return MessageTypeEnum.DelayWithAckSendMessage.getMessageType();
    }
}
