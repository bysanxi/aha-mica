package cool.et.mica.spring.event.subscriber;

import cool.et.mica.event.common.DomainEventNameMapping;
import cool.et.mica.event.messaging.consumer.MessageConsumer;
import cool.et.mica.event.subscriber.DomainEventDispatcher;
import cool.et.mica.event.subscriber.DomainEventDispatcherFactory;
import cool.et.mica.event.subscriber.DomainEventHandlers;

public class SpringDomainEventDispatcherFactory extends DomainEventDispatcherFactory {

    public SpringDomainEventDispatcherFactory(MessageConsumer messageConsumer, DomainEventNameMapping domainEventNameMapping) {
        super(messageConsumer, domainEventNameMapping);
    }

    @Override
    public DomainEventDispatcher make(String eventDispatcherId, DomainEventHandlers domainEventHandlers) {
        return new DomainEventDispatcher(eventDispatcherId, domainEventHandlers, messageConsumer, domainEventNameMapping);
    }
}

