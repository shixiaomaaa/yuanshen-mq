package com.yuanshen.mq.service.impl;

import com.yuanshen.mq.ConnectServerStart;
import com.yuanshen.mq.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class AuthServiceImpl implements AuthService {


    @Autowired
    private ConnectServerStart connectServerStart;


    @Override
    public void login() {
        connectServerStart.start();
    }





}
