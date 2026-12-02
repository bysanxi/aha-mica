package com.kitaha.mica.event.publisher;

import com.kitaha.mica.event.common.DomainEvent;
import com.kitaha.mica.event.common.DomainEventNameMapping;
import com.kitaha.mica.event.common.EventUtil;
import com.kitaha.mica.event.messaging.producer.MessageProducer;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class DomainEventPublisherImpl implements DomainEventPublisher {

    private MessageProducer messageProducer;

    private DomainEventNameMapping domainEventNameMapping;

    public DomainEventPublisherImpl(MessageProducer messageProducer, DomainEventNameMapping domainEventNameMapping) {
        this.messageProducer = messageProducer;
        this.domainEventNameMapping = domainEventNameMapping;
    }

    @Override
    public void publish(String aggregateType, Object aggregateId, List<DomainEvent> domainEvents) {
        publish(aggregateType, aggregateId, Collections.emptyMap(), domainEvents);
    }

    @Override
    public void publish(String aggregateType,
                        Object aggregateId,
                        Map<String, String> headers,
                        List<DomainEvent> domainEvents) {

        for (DomainEvent event : domainEvents) {
            messageProducer.send(aggregateType,
                    EventUtil.makeMessageForDomainEvent(aggregateType, aggregateId, headers, event,
                            domainEventNameMapping.eventToExternalEventType(aggregateType, event)));

        }
    }
}
