package com.kitaha.mica.event.consumer.rabbitmq;

import com.kitaha.mica.event.consumer.common.MessageConsumerImplementation;
import com.kitaha.mica.spring.consumer.common.TramConsumerCommonConfiguration;
import com.kitaha.mica.messaging.rabbitmq.spring.consumer.MessageConsumerRabbitMQConfiguration;
import com.kitaha.mica.messaging.rabbitmq.spring.consumer.MessageConsumerRabbitMQImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({MessageConsumerRabbitMQConfiguration.class, TramConsumerCommonConfiguration.class,})
public class EventuateTramRabbitMQMessageConsumerConfiguration {
    @Bean
    public MessageConsumerImplementation messageConsumerImplementation(MessageConsumerRabbitMQImpl messageConsumerRabbitMQ) {
        return new EventuateTramRabbitMQMessageConsumer(messageConsumerRabbitMQ);
    }
}
