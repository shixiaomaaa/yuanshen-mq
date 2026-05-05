package com.yuanshen.mq.enums;

import lombok.Getter;

@Getter
public enum MessageTypeEnum {
    SendMessage(1),
    TestMessage(2),
    ClientRegisterServerMessage(3),
    ClientRegisterServerResponseMessage(4),
    MqSendCommonMessage(5),
    MqSendAckMessage(6),
    AckResponseMessage(7),
    RpcRegisterMessage(8),
    TopicRegisterMessage(9),
    TopicRegisterResponseMessage(12),
    BrokerRegisterMessage(10),
    BrokerRegisterResponseMessage(11),
    ClientListenMessage(13),
    ClientListenResponseMessage(14),
    NoMessageResponseMessage(16),
    OnceSendMessage(15),
    ACKSendMessage(17),
    ACKSendResponseMessage(18),
    DelayWithAckSendMessage(19),
    ClientRegisterBrokerMessage(20),
    HeartMessage(21),
    SpeedLimitMessage(22)
    ;

    private final int messageType;

    MessageTypeEnum(int messageType) {
        this.messageType = messageType;
    }


}
