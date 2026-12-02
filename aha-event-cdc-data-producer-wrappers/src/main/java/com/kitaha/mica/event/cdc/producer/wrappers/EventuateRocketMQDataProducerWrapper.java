package com.kitaha.mica.event.cdc.producer.wrappers;

import com.kitaha.mica.event.cdc.local.common.DataProducer;
import com.kitaha.mica.messaging.rocketmq.producer.EventuateRocketMQProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CompletableFuture;

public class EventuateRocketMQDataProducerWrapper implements DataProducer {

    private Logger logger = LoggerFactory.getLogger(getClass());

    private EventuateRocketMQProducer eventuateRocketMQProducer;

    public EventuateRocketMQDataProducerWrapper(EventuateRocketMQProducer eventuateRocketMQProducer) {
        this.eventuateRocketMQProducer = eventuateRocketMQProducer;
    }

    @Override
    public CompletableFuture<?> send(String topic, String key, String body) {
        return eventuateRocketMQProducer.send(topic, key, body);
    }

    @Override
    public void close() {
        logger.info("closing EventuateRocketMQProducerWrapper");
        eventuateRocketMQProducer.close();
        logger.info("closed EventuateRocketMQProducerWrapper");
    }
}
