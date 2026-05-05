# genshin-impact-mq

## 介绍

手搓rocketmq简易版框架

## 软件架构

Netty+springboot

## 安装教程

### 本地运行--源码运行

* 1、拉取源码并用idea打开
* 2、找到maven生命周期中的mq-parent，执行install

![捕获](assets/捕获.PNG)

* 3、找到broker与server端，打开SpringBoot启动类(XXXApplication)并启动

![捕获2](assets/捕获2.PNG)

* 4、在自己的项目中添加依赖

~~~ xml
        <dependency>
            <groupId>com.yuanshen.mq</groupId>
            <artifactId>yuanshen-mq-client</artifactId>
            <version>1.0-SNAPSHOT</version>
        </dependency>
~~~



### 本地运行---一键运行

* 1、找到deploy/windows/start.bat 双击启动即可
* 2、在自己的项目中添加依赖

~~~ xml
        <dependency>
            <groupId>com.yuanshen.mq</groupId>
            <artifactId>yuanshen-mq-client</artifactId>
            <version>1.0-SNAPSHOT</version>
        </dependency>
~~~







### docker运行

* 1、进入delop/docker目录
* 2、双击install.bat
* 3、将mq-broker和mq-server文件夹移入服务器中
* 4、进入mq-server 依次执行

~~~ bash
docker build -t yuanshen-mq-server .
~~~

~~~ bash
docker run --name yuanshen-mq-server -p 18000:18000 -idt yuanshen-mq-server
~~~

* 5、进入mq-broker 执行

~~~ bash
docker build -t yuanshen-mq-broker .
~~~

~~~ bash
docker run --name yuanshen-mq-broker -e yuanshen.mq.server.host=(改为服务器ip) -p 19000:19000 -idt yuanshen-mq-broker
~~~

(注意：server必须优先于broker端启动)



## 使用教程

* 为方便开发 取名都以YuanShen开头，配置都以yuanshen开头，若忘记直接输前缀提示即可

### 生产消息

* 各种消息特点已用注释形式说明
* 只需在idea中将鼠标放在方法上即可显示

![捕获3](assets/捕获3.PNG)

* 使用示例

~~~ java
    @Autowired
    private YuanShenMqClientUtil yuanShenMqClientUtil;
	public void sendMessage(){
        //发送一次性消息(消息关联的topic，消息体)
        yuanShenMqClientUtil.sendOnceMessage("oneMessage","ok");
        //发送ack消息，会阻塞主线程，直到消息被成功发送或超过最大重试次数
        yuanShenMqClientUtil.sendAckMessage("ackMessage","ok");
        //发送延迟消息(消息关联的topic，消息体，延迟时间)
        yuanShenMqClientUtil.sendDelayWithAckMessage("delayAckMessage","ok", 10000L);
        //发送限流消息(消息关联的topic，消息体，限流速度（每单位毫秒进行一次消费）)
        yuanShenMqClientUtil.sendSpeedLimitMessage("speedMessage","ok",100L)
        
        
        //发送异步ack消息
        //不会阻塞主线程
        //若成功发送则调用重写的onSuccess方法，若失败则调用onFail方法
        //若没有需要处理成功发送或失败发送后的逻辑，则第三个参数直接传null即可
        //优先使用该方法，发送效率提升100倍
        yuanShenMqClientUtil.sendAckMessageByAsync("ackMessage", "ok", new YuanShenAsyncMessageListen() {
            @Override
            public void onSuccess(Object data) {
                System.out.println(data+" 发送成功");
            }

            @Override
            public void onFail(Object data) {
                System.out.println(data+" 发送失败，准备回滚数据");
            }
        });
    }
~~~



### 消费消息

* 1、创建消息类
* 2、使用 @YuanShenMqConsume(topname) 声明是一个消费类并关联需要消费的topic
* 3、继承YuanShenMqListenner<T>接口，泛型为接受数据的类型，例如你发送的是String类型，泛型里的T就写成String
* 4、重写onMessage方法
* 5、当有数据时，底层会调用您重写的onMessage方法 



* 使用实例

~~~java
@YuanShenMqConsume(topicName = "onceMessage")
public class OnceMessageListen extends YuanShenMqListener<String> {
    @Override
    public void onMessage(String message) {
        System.out.println(message);
    }
}

~~~

(若发送的是ack消息，您的消费者消费失败时，请抛出任意异常，MQ会重新发送)

### 相关配置

* 配置都以yuanshen开头，并添加注释，在idea中可根据提示输入

  

  ![image-20251031152301870](assets/image-20251031152301870.png)

* 常见配置

~~~ yaml
spring:
  application:
    name: yuanshen_mq_client #客户端名采用服务名，不指定会随机生成
  
yuanshen:
  mq:
    client:
      ack-message-consumer-retry-count: 3    #消费者最大重试次数，-1为无限次重试(只在ack消息有效)
      ack-message-consumer-timeout: 1000     #消费者消费的超时时间，超时后会进行重试(只在ack消息有效)
      ack-message-consumer-retry-time: 100	 #消费者发送失败后再次发送的时间间隔 (只在ack消息有效)
      ack-message-producer-retry-count: 4    #生产者最大重试次数（只在ack消息有效）
      ack-message-producer-retry-time: 0     #生产者发送失败后再次发送的时间间隔 (只在ack消息有效)
      ack-message-producer-time-out: 1000    #生产者发送消息的时间，超时后会进行重试(只在ack消息有效)
    broker:
      host: localhost #broker端的ip地址
      port: 19000 #broker端的端口
    server:
      host: localhost #server端的ip地址
      port: 18000 #server端的端口

~~~





## 更新日历



* 2025.10.26  初始化项目，完成broker,server互连和注册
* 2025.10.27  初始化client，完成topic注册
* 2025.10.28  完成一次性消息生产和消费
* 2025.10.29  使用观察者模式优化长轮询，若client在broker中超时未取得消息，则返回NoMessage,等待下次处理
* 2025.10.30  完成ack消息的生产和消费
* 2025.10.31  完成延迟消息的生产和消费
* 2025.11.1   完成client连接broker和server端的重连机制，文档完善
* 2025.11.2   完成非阻塞式生产消息的功能
* 2025.12.16  完成限流式的消息功能