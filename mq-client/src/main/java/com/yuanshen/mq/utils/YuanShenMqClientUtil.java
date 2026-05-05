package com.yuanshen.mq.utils;

import com.yuanshen.mq.exception.SendMessageException;
import com.yuanshen.mq.exception.AckResponseException;
import com.yuanshen.mq.model.AckSendMessage;
import com.yuanshen.mq.model.OnceMqMessage;
import com.yuanshen.mq.model.YuanShenAsyncMessageListen;

public interface YuanShenMqClientUtil {
    /**
     * 发送一次性消息
     * <p>
     * 该方法提供一次性消息发送功能，具有以下特点：
     * <ul>
     *   <li>只管生产和消费消息，无 ACK 确认机制</li>
     *   <li>存在消息丢失的风险</li>
     *   <li>天然的幂等性，无重复消费问题</li>
     *   <li>若同一个topic绑定多个消费者，只会有一个消费者消费该消息</li>
     * </ul>
     *
     * @param topic 消息主题，不能为 null 或空字符串
     * @param data  消息数据，不能为 null
     * @throws SendMessageException 当参数无效或连接失败时抛出
     * @see OnceMqMessage
     */

    void sendOnceMessage(String topic, Object data);


    /**
     * 发送ack消息
     * <p>
     * 该方法提供ack消息发送功能，具有以下特点：
     * <ul>
     *   <li>----该方法会阻塞主线程----</li>
     *   <li>具有生产者和消费者的确认机制</li>
     *   <li>有重复消费问题，做好幂等性</li>
     *   <li>若超过生产者的最大重试次数，则抛异常。若超过消费者最大重试次数，则丢弃消息</li>
     *   <li>若同一个topic绑定多个消费者，只会有一个消费者消费该消息</li>
     * </ul>
     *
     * @param topic 消息主题，不能为 null 或空字符串
     * @param data  消息数据，不能为 null
     * @throws AckResponseException 当重试超过最大次数时抛出
     * @throws SendMessageException 当参数无效或连接失败时抛出
     * @see AckSendMessage
     */
    void sendAckMessage(String topic, Object data);

    /**
     * 异步发送一个延迟消息(单位毫秒)
     * 该方法提供ack消息延迟发送功能，具有以下特点：
     * <ul>
     *     <li>----该方法会阻塞主线程-------</li>
     *   <li>具有生产者和消费者的确认机制</li>
     *   <li>有重复消费问题，做好幂等性</li>
     *   <li>若超过生产者的最大重试次数，则抛异常。若超过消费者最大重试次数，则丢弃消息</li>
     *   <li>若同一个topic绑定多个消费者，只会有一个消费者消费该消息</li>
     * </ul>
     * </ul>
     *
     * @param topic     消息主题，不能为 null 或空字符串
     * @param data      消息数据，不能为 null
     * @param delayTime 单位毫秒
     */

    void sendDelayWithAckMessage(String topic, Object data, Long delayTime);

    /**
     * 发送ack消息
     * <p>
     * 该方法提供ack消息发送功能，具有以下特点：
     * <ul>
     *   <li>----该方法不会阻塞主线程，采用异步形式----</li>
     *   <li>若发送成功后会调用您重写的onSuccess方法，失败会调用onFail方法，来做后续操作</li>
     *   <li>具有生产者和消费者的确认机制</li>
     *   <li>有重复消费问题，做好幂等性</li>
     *   <li>若超过生产者的最大重试次数，则抛异常。若超过消费者最大重试次数，则丢弃消息</li>
     *   <li>若同一个topic绑定多个消费者，只会有一个消费者消费该消息</li>
     * </ul>
     *
     * @param topic 消息主题，不能为 null 或空字符串
     * @param data  消息数据，不能为 null
     * @param yuanShenAsyncMessageListen 异步监听接口，处理成功发送或失败发送后的逻辑
     * @throws SendMessageException 当参数无效或连接失败时抛出
     * @see AckSendMessage
     */
    void sendAckMessageByAsync(String topic, Object data, YuanShenAsyncMessageListen yuanShenAsyncMessageListen);


    /**
     * 异步发送一个延迟消息(单位毫秒)
     * 该方法提供ack消息延迟发送功能，具有以下特点：
     * <ul>
     *   <li>----该方法不会阻塞主线程，采用异步形式----</li>
     *   <li>若发送成功后会调用您重写的onSuccess方法，失败会调用onFail方法，来做后续操作</li>
     *   <li>具有生产者和消费者的确认机制</li>
     *   <li>有重复消费问题，做好幂等性</li>
     *   <li>若超过生产者的最大重试次数，则抛异常。若超过消费者最大重试次数，则丢弃消息</li>
     *   <li>若同一个topic绑定多个消费者，只会有一个消费者消费该消息</li>
     * </ul>
     *
     * @param topic     消息主题，不能为 null 或空字符串
     * @param data      消息数据，不能为 null
     * @param delayTime 单位毫秒
     * @param yuanShenAsyncMessageListen 异步监听接口，处理成功发送或失败发送后的逻辑
     */
    void sendDelayWithAckMessageByAsync(String topic, Object data, Long delayTime, YuanShenAsyncMessageListen yuanShenAsyncMessageListen);


    /**
     * 同步发送一个限速消息(单位毫秒)
     * 该方法为一次性消息具有以下特点：
     * <ul>
     *   <li>----该方法会阻塞主线程,直到消息发送----</li>
     *   <li>为一次性消息，不保证至少一次发送，有消息丢失风险</li>
     *   <li>同一个topic中的消息进行限速处理，保证单位毫秒内最多只有一个消息被消费</li>
     *   <li>若同一个topic绑定多个消费者，只会有一个消费者消费该消息</li>
     * </ul>
     *
     * @param topic     消息主题，不能为 null 或空字符串
     * @param data      消息数据，不能为 null
     * @param speed     单位毫秒内最多流入一条数据
     */
    void sendSpeedLimitMessage(String topic,Object data,Long speed);
}
