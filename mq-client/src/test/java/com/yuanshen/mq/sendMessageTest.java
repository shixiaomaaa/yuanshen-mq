package com.yuanshen.mq;


import com.yuanshen.mq.utils.YuanShenMqClientUtilImpl;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@SpringBootTest
@RunWith(SpringRunner.class)
@Slf4j
public class sendMessageTest {

    @Autowired
    private YuanShenMqClientUtilImpl yuanShenMqClientUtilImpl;

    @Test
    public void sendMessage(){
        yuanShenMqClientUtilImpl.sendOnceMessage("123","你好");
    }
}
