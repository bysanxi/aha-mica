package com.kitaha.mica.spring.event.publisher;

import com.kitaha.mica.event.common.DomainEventNameMapping;
import com.kitaha.mica.event.messaging.producer.MessageProducer;
import com.kitaha.mica.event.publisher.DomainEventPublisher;
import com.kitaha.mica.event.publisher.DomainEventPublisherImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventPublisherConfiguration {

    @Bean
    public DomainEventPublisher domainEventPublisher(MessageProducer messageProducer, DomainEventNameMapping domainEventNameMapping) {
        return new DomainEventPublisherImpl(messageProducer, domainEventNameMapping);
    }
}
