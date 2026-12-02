package com.kitaha.mica.spring.event.subscriber;

import com.kitaha.mica.event.common.DomainEventNameMapping;
import com.kitaha.mica.event.messaging.consumer.MessageConsumer;
import com.kitaha.mica.event.subscriber.DomainEventDispatcher;
import com.kitaha.mica.event.subscriber.DomainEventDispatcherFactory;
import com.kitaha.mica.event.subscriber.DomainEventHandlers;

public class SpringDomainEventDispatcherFactory extends DomainEventDispatcherFactory {

    public SpringDomainEventDispatcherFactory(MessageConsumer messageConsumer, DomainEventNameMapping domainEventNameMapping) {
        super(messageConsumer, domainEventNameMapping);
    }

    @Override
    public DomainEventDispatcher make(String eventDispatcherId, DomainEventHandlers domainEventHandlers) {
        return new DomainEventDispatcher(eventDispatcherId, domainEventHandlers, messageConsumer, domainEventNameMapping);
    }
}

