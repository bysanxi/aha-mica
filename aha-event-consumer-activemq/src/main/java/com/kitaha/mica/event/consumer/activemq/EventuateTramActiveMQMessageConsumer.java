package com.kitaha.mica.event.consumer.activemq;

import com.kitaha.mica.event.common.json.mapper.JSonMapper;
import com.kitaha.mica.event.consumer.common.MessageConsumerImplementation;
import com.kitaha.mica.event.messaging.common.MessageImpl;
import com.kitaha.mica.event.messaging.consumer.MessageHandler;
import com.kitaha.mica.event.messaging.consumer.MessageSubscription;
import com.kitaha.mica.messaging.activemq.spring.consumer.MessageConsumerActiveMQImpl;
import com.kitaha.mica.messaging.activemq.spring.consumer.Subscription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

public class EventuateTramActiveMQMessageConsumer implements MessageConsumerImplementation {
    private Logger logger = LoggerFactory.getLogger(getClass());

    private MessageConsumerActiveMQImpl messageConsumerActiveMQ;

    public EventuateTramActiveMQMessageConsumer(MessageConsumerActiveMQImpl messageConsumerActiveMQ) {
        this.messageConsumerActiveMQ = messageConsumerActiveMQ;
    }

    @Override
    public MessageSubscription subscribe(String subscriberId, Set<String> channels, MessageHandler handler) {
        logger.info("Subscribing: subscriberId = {}, channels = {}", subscriberId, channels);

        Subscription subscription = messageConsumerActiveMQ.subscribe(subscriberId,
                channels, message -> handler.accept(JSonMapper.fromJson(message.getPayload(), MessageImpl.class)));

        logger.info("Subscribed: subscriberId = {}, channels = {}", subscriberId, channels);

        return subscription::close;
    }

    @Override
    public String getId() {
        return messageConsumerActiveMQ.getId();
    }

    @Override
    public void close() {
        logger.info("Closing consumer");
        messageConsumerActiveMQ.close();
        logger.info("Closed consumer");
    }
}
