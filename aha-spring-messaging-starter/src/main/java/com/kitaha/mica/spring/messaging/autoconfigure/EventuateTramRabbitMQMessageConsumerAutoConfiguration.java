package com.kitaha.mica.spring.messaging.autoconfigure;

import com.kitaha.mica.event.consumer.common.MessageConsumerImplementation;
import com.kitaha.mica.event.consumer.rabbitmq.EventuateTramRabbitMQMessageConsumerConfiguration;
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

