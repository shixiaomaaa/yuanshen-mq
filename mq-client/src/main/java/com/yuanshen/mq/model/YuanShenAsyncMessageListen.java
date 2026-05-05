package com.yuanshen.mq.model;

public interface YuanShenAsyncMessageListen {

    public  void onSuccess(Object data);
    public  void onFail(Object data);
}
