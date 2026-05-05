package com.yuanshen.mq.factory;

import com.yuanshen.mq.enums.MessageTypeEnum;
import com.yuanshen.mq.model.*;

import java.util.HashMap;

public class MessageFactory {
    private static HashMap<Integer, Class<?>> hashMap=new HashMap<>();

    static {
        hashMap.put(MessageTypeEnum.SendMessage.getMessageType(), SendMessage.class);
        hashMap.put(MessageTypeEnum.TestMessage.getMessageType(), TestMessage.class);
        hashMap.put(MessageTypeEnum.ClientRegisterServerMessage.getMessageType(), ClientRegisterServerMessage.class);
        hashMap.put(MessageTypeEnum.ClientRegisterServerResponseMessage.getMessageType(), ClientRegisterServerResponseMessage.class );
        hashMap.put(MessageTypeEnum.TopicRegisterMessage.getMessageType(), TopicRegisterMessage.class);
        hashMap.put(MessageTypeEnum.AckResponseMessage.getMessageType(), AckResponseMessage.class);
        hashMap.put(MessageTypeEnum.MqSendCommonMessage.getMessageType(), MqSendCommonMessage.class);
        hashMap.put(MessageTypeEnum.TopicRegisterMessage.getMessageType(), TopicRegisterMessage.class);
        hashMap.put(MessageTypeEnum.TopicRegisterResponseMessage.getMessageType(), TopicRegisterResponseMessage.class);
        hashMap.put(MessageTypeEnum.BrokerRegisterMessage.getMessageType(), BrokerRegisterMessage.class);
        hashMap.put(MessageTypeEnum.BrokerRegisterResponseMessage.getMessageType(), BrokerRegisterResponseMessage.class);
        hashMap.put(MessageTypeEnum.ClientListenMessage.getMessageType(), ClientListenMessage.class);
        hashMap.put(MessageTypeEnum.OnceSendMessage.getMessageType(), OnceMqMessage.class);
        hashMap.put(MessageTypeEnum.ACKSendMessage.getMessageType(), AckSendMessage.class);
        hashMap.put(MessageTypeEnum.AckResponseMessage.getMessageType(), AckResponseMessage.class);
        hashMap.put(MessageTypeEnum.ACKSendResponseMessage.getMessageType(), AckSendResponseMessage.class);
        hashMap.put(MessageTypeEnum.NoMessageResponseMessage.getMessageType(),NoMessageResponseMessage.class);
        hashMap.put(MessageTypeEnum.DelayWithAckSendMessage.getMessageType(), DelayWithAckSendMessage.class);
        hashMap.put(MessageTypeEnum.ClientRegisterBrokerMessage.getMessageType(), ClientRegisterBrokerMessage.class);
        hashMap.put(MessageTypeEnum.HeartMessage.getMessageType(), HurtMessage.class);
        hashMap.put(MessageTypeEnum.SpeedLimitMessage.getMessageType(), SpeedLimitMessage.class);
    }


    public static Class<?>getClass(int messageType){
        if(hashMap.containsKey(messageType))return hashMap.get(messageType);
        return Message.class;
    }

}
