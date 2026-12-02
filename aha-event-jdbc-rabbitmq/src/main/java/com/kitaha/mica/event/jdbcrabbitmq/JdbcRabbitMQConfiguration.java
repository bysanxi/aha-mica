package com.kitaha.mica.event.jdbcrabbitmq;

import com.kitaha.mica.event.consumer.rabbitmq.EventuateTramRabbitMQMessageConsumerConfiguration;
import com.kitaha.mica.event.spring.messaging.producer.jdbc.TramMessageProducerJdbcConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({TramMessageProducerJdbcConfiguration.class,
        EventuateTramRabbitMQMessageConsumerConfiguration.class})
public class JdbcRabbitMQConfiguration {
}
