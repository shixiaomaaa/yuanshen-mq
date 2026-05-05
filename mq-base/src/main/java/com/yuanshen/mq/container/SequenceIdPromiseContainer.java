package com.yuanshen.mq.container;


import io.netty.util.concurrent.Promise;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class SequenceIdPromiseContainer {

    private ConcurrentHashMap<Long, Promise<Object>>longPromiseConcurrentHashMap=new ConcurrentHashMap<>();


    public void put(Long sequenceId,Promise<Object> promise){
        longPromiseConcurrentHashMap.put(sequenceId,promise);
    }

    public void clear(){
        while (!longPromiseConcurrentHashMap.isEmpty()){
            longPromiseConcurrentHashMap.forEach((k,v)->{
                v.setFailure(new RuntimeException("connect reset"));
            });


            longPromiseConcurrentHashMap.clear();
        }
    }

    public Promise<Object> remove(Long sequenceId){
        return longPromiseConcurrentHashMap.remove(sequenceId);
    }
}
