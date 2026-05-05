package com.yuanshen.mq.listener;


import com.yuanshen.mq.annotation.YuanShenMqConsume;
import lombok.Data;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

/**
 * <p>监听器接口</p>
 * 泛型指定接受数据的类型，这样就不用强转了
 * <br>当有数据时会调用你重写的onMessage方法，形参为接受的数据
 * @param <T>
 */
@Data
public abstract class YuanShenMqListener<T> {
    private final Type type;

    protected YuanShenMqListener() {
        Type superClass = getClass().getGenericSuperclass();
        this.type = ((ParameterizedType) superClass).getActualTypeArguments()[0];
    }

    public abstract void onMessage(T message);
    public String getTopic(){
        YuanShenMqConsume annotation = this.getClass().getAnnotation(YuanShenMqConsume.class);
        return annotation==null?"": annotation.topicName();
    }
}
