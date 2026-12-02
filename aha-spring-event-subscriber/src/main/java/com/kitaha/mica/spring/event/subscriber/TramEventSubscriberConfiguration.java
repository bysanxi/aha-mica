package com.kitaha.mica.spring.event.subscriber;

import com.kitaha.mica.event.common.DomainEventNameMapping;
import com.kitaha.mica.event.messaging.consumer.MessageConsumer;
import com.kitaha.mica.event.subscriber.DomainEventDispatcherFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TramEventSubscriberConfiguration {

    @Bean
    public DomainEventDispatcherFactory domainEventDispatcherFactory(MessageConsumer messageConsumer, DomainEventNameMapping domainEventNameMapping) {
        return new SpringDomainEventDispatcherFactory(messageConsumer, domainEventNameMapping);
    }
}
