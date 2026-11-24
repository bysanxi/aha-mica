package cool.et.mica.spring.event.publisher;

import cool.et.mica.event.common.DomainEventNameMapping;
import cool.et.mica.event.messaging.producer.MessageProducer;
import cool.et.mica.event.publisher.DomainEventPublisher;
import cool.et.mica.event.publisher.DomainEventPublisherImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventPublisherConfiguration {

    @Bean
    public DomainEventPublisher domainEventPublisher(MessageProducer messageProducer, DomainEventNameMapping domainEventNameMapping) {
        return new DomainEventPublisherImpl(messageProducer, domainEventNameMapping);
    }
}
