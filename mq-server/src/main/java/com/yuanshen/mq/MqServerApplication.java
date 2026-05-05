package com.yuanshen.mq;


import com.yuanshen.mq.utils.IconPrintUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MqServerApplication implements CommandLineRunner {

    @Autowired
    private MqServerStart mqServerStart;

    public static void main(String[] args)  {
        SpringApplication.run(MqServerApplication.class,args);

    }

    @Override
    public void run(String... args) throws Exception {
        IconPrintUtil.start();
        mqServerStart.start();
    }
}
