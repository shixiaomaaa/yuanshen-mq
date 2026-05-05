package com.yuanshen.mq.listener;

import com.yuanshen.mq.ConnectBrokerStart;
import com.yuanshen.mq.ConnectServerStart;
import com.yuanshen.mq.utils.IconPrintUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ApplicationStartListen implements CommandLineRunner {
    @Autowired
    private ConnectBrokerStart connectBrokerStart;
    @Autowired
    private ConnectServerStart connectServerStart;


    @Override
    public void run(String... args) throws Exception {
        connectBrokerStart.start();
        connectServerStart.start();
        IconPrintUtil.start();
    }
}
