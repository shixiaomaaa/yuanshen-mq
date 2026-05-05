package com.yuanshen.mq.enums;

public enum MessageSerializeEnum {
    JSON(1);


    private int type;

    MessageSerializeEnum(int type) {
        this.type = type;
    }


    public int getMessageType() {
        return type;
    }
}
