package com.kitaha.mica.messaging.rocketmq.basic.consumer;

import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.*;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.common.message.MessageQueue;
import org.apache.rocketmq.common.topic.TopicValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class DefaultRocketMQMessageConsumer implements RocketMQMessageConsumer {

  private final DefaultMQPushConsumer delegateConsumer;

  private final DefaultMQProducer delegateProducer;

  public DefaultRocketMQMessageConsumer(DefaultMQProducer delegateProducer, DefaultMQPushConsumer targetConsumer) {
    this.delegateConsumer = targetConsumer;
    this.delegateProducer = delegateProducer;
  }

  @Override
  public void createTopic(String topic) {
    try {
      delegateProducer.createTopic(TopicValidator.AUTO_CREATE_TOPIC_KEY_TOPIC, topic, 4, Map.of());
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public void subscribe(String topic) {
    try {
      delegateConsumer.subscribe(topic, "*");
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public List<MessageQueue> partitionsFor(String topic) {
    List<MessageQueue> queues = new ArrayList<>(0);
    try {
      List<MessageQueue> messageQueues = delegateProducer.fetchPublishMessageQueues(topic);
      queues.addAll(messageQueues);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    return queues;
  }

  @Override
  public void register(Consumer<List<MessageExt>> consumer) {
    // 设置每个消费者实例最大并发处理的队列数
    delegateConsumer.setConsumeThreadMin(1);
    delegateConsumer.setConsumeThreadMax(1);

    // 设置消费者单次消费消息的最大数量
    delegateConsumer.setConsumeMessageBatchMaxSize(1);

    delegateConsumer.registerMessageListener(new MessageListenerOrderly() {
      @Override
      public ConsumeOrderlyStatus consumeMessage(List<MessageExt> msgs, ConsumeOrderlyContext context) {
        // 设置消费者的锁定时间
        context.setAutoCommit(true);
        try {
          consumer.accept(msgs);
          return ConsumeOrderlyStatus.SUCCESS;
        } catch (Exception e) {
          return ConsumeOrderlyStatus.SUSPEND_CURRENT_QUEUE_A_MOMENT;
        }
      }
    });
  }

  public void start() {
    try {
      delegateProducer.start();
      delegateConsumer.start();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public void close() {
    delegateConsumer.shutdown();
  }
}
