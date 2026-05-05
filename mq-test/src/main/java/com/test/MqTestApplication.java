package com.test;

import com.test.model.People;
import com.yuanshen.mq.model.YuanShenAsyncMessageListen;
import com.yuanshen.mq.utils.YuanShenMqClientUtil;
import com.yuanshen.mq.utils.YuanShenMqClientUtilImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MqTestApplication implements CommandLineRunner {
    @Autowired
    private YuanShenMqClientUtil yuanShenMqClientUtil;


    public static void main(String[] args) {
        SpringApplication.run(MqTestApplication.class,args);
    }

    @Override
    public void run(String... args) throws Exception {
        //发送一次性消息(消息关联的topic，消息体)
        People p=new People();
        p.setAge(12);
        p.setName("xm");

        yuanShenMqClientUtil.sendOnceMessage("onceMessage",p);
        //发送异步ack消息
        yuanShenMqClientUtil.sendAckMessageByAsync("ackMessage", "ok", new YuanShenAsyncMessageListen() {
            @Override
            public void onSuccess(Object data) {
                System.out.println(data+" 发送成功");
            }

            @Override
            public void onFail(Object data) {
                System.out.println(data+" 发送失败，准备回滚数据");
            }
        });

        yuanShenMqClientUtil.sendDelayWithAckMessage("ackMessage", "ok",1000L);


    }
}
