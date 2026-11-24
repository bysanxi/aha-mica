package cool.et.mica.event.consumer.rabbitmq;

import cool.et.mica.event.consumer.common.MessageConsumerImplementation;
import cool.et.mica.spring.consumer.common.TramConsumerCommonConfiguration;
import cool.et.messaging.rabbitmq.spring.consumer.MessageConsumerRabbitMQConfiguration;
import cool.et.messaging.rabbitmq.spring.consumer.MessageConsumerRabbitMQImpl;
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
