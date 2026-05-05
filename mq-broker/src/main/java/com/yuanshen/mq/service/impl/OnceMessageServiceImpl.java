package com.yuanshen.mq.service.impl;


import com.yuanshen.mq.enums.MessageTypeEnum;
import com.yuanshen.mq.model.Message;
import com.yuanshen.mq.service.MessageService;
import io.netty.channel.Channel;
import org.springframework.stereotype.Service;


// MessageTypeEnum.OnceSendMessage
@Service("15")
public class OnceMessageServiceImpl  implements MessageService {
    @Override
    public boolean execute(Message message, Channel channel) {
        channel.writeAndFlush(message);
        return true;
    }
}
