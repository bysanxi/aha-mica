package com.kitaha.mica.messaging.rocketmq.basic.consumer;

import org.apache.rocketmq.client.consumer.MQPushConsumer;

import java.util.Properties;

public interface IMQPushConsumerCustomizer {
    void customizer(MQPushConsumer consumer, Properties properties);
}
