package com.yuanshen.mq.exception;

public class AckResponseException extends RuntimeException{
    public AckResponseException(String message) {
        super(message);
    }
}
