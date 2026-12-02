package com.kitaha.mica.event.consumer.rabbitmq;

import com.kitaha.mica.event.common.json.mapper.JSonMapper;
import com.kitaha.mica.event.consumer.common.MessageConsumerImplementation;
import com.kitaha.mica.event.messaging.common.MessageImpl;
import com.kitaha.mica.event.messaging.consumer.MessageHandler;
import com.kitaha.mica.event.messaging.consumer.MessageSubscription;
import com.kitaha.mica.messaging.rabbitmq.spring.consumer.MessageConsumerRabbitMQImpl;
import com.kitaha.mica.messaging.rabbitmq.spring.consumer.Subscription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

public class EventuateTramRabbitMQMessageConsumer implements MessageConsumerImplementation {
    private Logger logger = LoggerFactory.getLogger(getClass());

    private MessageConsumerRabbitMQImpl messageConsumerRabbitMQ;

    public EventuateTramRabbitMQMessageConsumer(MessageConsumerRabbitMQImpl messageConsumerRabbitMQ) {
        this.messageConsumerRabbitMQ = messageConsumerRabbitMQ;
    }

    @Override
    public MessageSubscription subscribe(String subscriberId, Set<String> channels, MessageHandler handler) {
        logger.info("Subscribing: subscriberId = {}, channels = {}", subscriberId, channels);

        Subscription subscription = messageConsumerRabbitMQ.subscribe(subscriberId,
                channels, message -> handler.accept(JSonMapper.fromJson(message.getPayload(), MessageImpl.class)));

        logger.info("Subscribed: subscriberId = {}, channels = {}", subscriberId, channels);

        return subscription::close;
    }

    @Override
    public String getId() {
        return messageConsumerRabbitMQ.getId();
    }

    @Override
    public void close() {
        logger.info("Closing consumer");
        messageConsumerRabbitMQ.close();
        logger.info("Closed consumer");
    }
}

