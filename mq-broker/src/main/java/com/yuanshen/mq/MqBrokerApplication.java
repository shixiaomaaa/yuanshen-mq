package com.yuanshen.mq;


import com.yuanshen.mq.service.LoginService;
import com.yuanshen.mq.utils.IconPrintUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MqBrokerApplication implements CommandLineRunner {

    @Autowired
    private LoginService loginService;


    public static void main(String[] args) {
        SpringApplication.run(MqBrokerApplication.class,args);
    }

    @Override
    public void run(String... args) throws Exception {
        loginService.tryLoginAndOpenConnect();
        IconPrintUtil.start();
    }
}
