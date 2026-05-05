package com.yuanshen.mq.model;


import com.yuanshen.mq.enums.MessageTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TopicRegisterResponseMessage extends Message{
    private int code;
    private String data;
    private Throwable throwable;
    private int topicRegisterClientNumber;




    @Override
    public int getMessageType() {
        return MessageTypeEnum.TopicRegisterResponseMessage.getMessageType();
    }
}
