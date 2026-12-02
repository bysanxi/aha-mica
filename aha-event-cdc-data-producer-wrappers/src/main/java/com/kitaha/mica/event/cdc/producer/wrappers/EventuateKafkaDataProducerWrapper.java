package com.kitaha.mica.event.cdc.producer.wrappers;

import com.kitaha.mica.event.cdc.local.common.DataProducer;
import com.kitaha.mica.messaging.kafka.producer.EventuateKafkaProducer;
import com.kitaha.mica.messaging.rocketmq.producer.EventuateRocketMQProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CompletableFuture;

public class EventuateKafkaDataProducerWrapper implements DataProducer {

    private Logger logger = LoggerFactory.getLogger(getClass());

    private EventuateKafkaProducer eventuateKafkaProducer;

    public EventuateKafkaDataProducerWrapper(EventuateKafkaProducer eventuateKafkaProducer) {
        this.eventuateKafkaProducer = eventuateKafkaProducer;
    }

    @Override
    public CompletableFuture<?> send(String topic, String key, String body) {
        return eventuateKafkaProducer.send(topic, key, body);
    }

    @Override
    public void close() {
        logger.info("closing EventuateRocketMQProducerWrapper");
        eventuateKafkaProducer.close();
        logger.info("closed EventuateRocketMQProducerWrapper");
    }
}
