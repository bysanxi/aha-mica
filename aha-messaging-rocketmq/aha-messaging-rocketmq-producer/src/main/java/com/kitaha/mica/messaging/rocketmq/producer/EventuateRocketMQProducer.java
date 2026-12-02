package com.kitaha.mica.messaging.rocketmq.producer;

import org.apache.commons.lang3.SerializationException;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.MessageQueueSelector;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.common.message.MessageQueue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class EventuateRocketMQProducer {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final DefaultMQProducer producer;

    private EventuateRocketMQPartitioner eventuateRocketMQPartitioner = new EventuateRocketMQPartitioner();

    public EventuateRocketMQProducer(String nameServerAddress) {
        producer = new DefaultMQProducer("eventuateRocketMQProducerGroup");
        producer.setNamesrvAddr(nameServerAddress);
        producer.setRetryTimesWhenSendFailed(3);
        try {
            producer.start();
        } catch (MQClientException e) {
            logger.error("Creating channel/connection failed", e);
            throw new RuntimeException(e);
        }
    }

    public CompletableFuture<?> send(String topic, String key, String body) {
        return send(topic, key, body.getBytes());
    }


    public CompletableFuture<?> send(String topic, String key, byte[] body) {
        Message message = new Message(topic, key, body);
        return send(message);
    }

    protected CompletableFuture<?> send(Message message) {
        CompletableFuture<Object> result = new CompletableFuture<>();
        try {
            Integer partition = partitionFor(message.getTopic(), message.getTags());

            producer.send(message, new MessageQueueSelector() {
                @Override
                public MessageQueue select(List<MessageQueue> mqs, Message msg, Object arg) {
                    Integer id = (Integer) arg;
                    int index = Math.abs(id) % mqs.size();
                    return mqs.get(index);
                }
            }, partition, new SendCallback() {
                @Override
                public void onSuccess(SendResult sendResult) {
                    result.complete(sendResult);
                }

                @Override
                public void onException(Throwable e) {
                    result.completeExceptionally(e);
                }
            });
        } catch (Exception e) {
            result.completeExceptionally(e);
        }
        return result;
    }

    private byte[] serialize(String topic, String key) {
        String encoding = StandardCharsets.UTF_8.name();
        try {
            return key == null ? null : key.getBytes(encoding);
        } catch (UnsupportedEncodingException var4) {
            throw new SerializationException("Error when serializing string to byte[] due to unsupported encoding " + encoding);
        }
    }

    private int partitionFor(String topic, String key) {
        byte[] keyBytes = serialize(topic, key);
        return eventuateRocketMQPartitioner.partition(topic, keyBytes, partitionsFor(topic));
    }

    private List<MessageQueue> partitionsFor(String topic) {
        try {
            return producer.fetchPublishMessageQueues(topic);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void close() {
        producer.shutdown();
    }
}
