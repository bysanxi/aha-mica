package cool.et.mica.spring.event.subscriber;

import cool.et.mica.event.common.DomainEventNameMapping;
import cool.et.mica.event.messaging.consumer.MessageConsumer;
import cool.et.mica.event.subscriber.DomainEventDispatcherFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TramEventSubscriberConfiguration {

    @Bean
    public DomainEventDispatcherFactory domainEventDispatcherFactory(MessageConsumer messageConsumer, DomainEventNameMapping domainEventNameMapping) {
        return new SpringDomainEventDispatcherFactory(messageConsumer, domainEventNameMapping);
    }
}
