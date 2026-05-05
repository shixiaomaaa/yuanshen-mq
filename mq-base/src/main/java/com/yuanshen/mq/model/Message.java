package com.yuanshen.mq.model;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.Serializable;


@Data
public abstract class Message implements Serializable {
    private int magic=1000;
    private int version=1;
    private int messageType;
    private Long sequenceId;
    private Object content;



    public abstract int getMessageType();
}
