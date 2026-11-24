package cool.et.mica.event.jdbcrabbitmq;

import cool.et.mica.event.consumer.rabbitmq.EventuateTramRabbitMQMessageConsumerConfiguration;
import cool.et.mica.event.spring.messaging.producer.jdbc.TramMessageProducerJdbcConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({TramMessageProducerJdbcConfiguration.class,
        EventuateTramRabbitMQMessageConsumerConfiguration.class})
public class JdbcRabbitMQConfiguration {
}
