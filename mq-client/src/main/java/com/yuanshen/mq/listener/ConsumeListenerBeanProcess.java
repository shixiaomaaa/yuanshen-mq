package com.yuanshen.mq.listener;


import com.yuanshen.mq.annotation.YuanShenMqConsume;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

//bean的后置处理器
//当bean初始化并加入到IOC容器成功后，开启consumer监听器
@Component
public class ConsumeListenerBeanProcess implements BeanPostProcessor, ApplicationContextAware {

    private ApplicationContext applicationContext;


    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {

        YuanShenMqConsume annotation = bean.getClass().getAnnotation(YuanShenMqConsume.class);
        if (annotation != null) {
            ConsumeListenerContainer consumeListenerContainer = new ConsumeListenerContainer(applicationContext, (YuanShenMqListener) bean);
            ((ConfigurableApplicationContext) applicationContext)
                    .getBeanFactory()
                    .registerSingleton("ConsumeListenerContainer_" + annotation.topicName(), consumeListenerContainer);
        }


        return BeanPostProcessor.super.postProcessAfterInitialization(bean, beanName);
    }
}
