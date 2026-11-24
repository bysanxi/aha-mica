package cool.et.mica.spring.messaging.autoconfigure;

import cool.et.mica.event.consumer.common.MessageConsumerImplementation;
import cool.et.mica.event.consumer.rabbitmq.EventuateTramRabbitMQMessageConsumerConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ConditionalOnClass(EventuateTramRabbitMQMessageConsumerConfiguration.class)
@ConditionalOnMissingBean(MessageConsumerImplementation.class)
@Import(EventuateTramRabbitMQMessageConsumerConfiguration.class)
public class EventuateTramRabbitMQMessageConsumerAutoConfiguration {
}

