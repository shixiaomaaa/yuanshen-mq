package com.yuanshen.mq.observer;

import com.yuanshen.mq.enums.MessageTypeEnum;
import com.yuanshen.mq.model.Message;
import com.yuanshen.mq.model.NoMessageResponseMessage;
import com.yuanshen.mq.service.MessageService;
import com.yuanshen.mq.utils.SpringContextUtil;
import io.netty.channel.Channel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;


import java.util.function.Consumer;
@Data
@AllArgsConstructor
public class ObserverImpl implements Observer {
    private Channel channel;
    private Long sequenceId;


    @Override
    public boolean onMessage(Message message) {
        message.setSequenceId(sequenceId);
        //DelayAckSendMessage 与 AckSendMessage 消费规则一致，故使用同一个MessageService
        MessageService messageService = SpringContextUtil.getBean(
                String.valueOf(
                        message.getMessageType()== MessageTypeEnum.DelayWithAckSendMessage.getMessageType() ?
                                MessageTypeEnum.ACKSendMessage.getMessageType():message.getMessageType())
                , MessageService.class);
        return messageService.execute(message,channel);

    }

    @Override
    public void sendNoMessageResponseMessage() {
        NoMessageResponseMessage noMessageResponseMessage=new NoMessageResponseMessage();
        noMessageResponseMessage.setSequenceId(sequenceId);
        channel.writeAndFlush(noMessageResponseMessage);
    }
}
