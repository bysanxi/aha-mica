package cool.et.mica.event.publisher;

import cool.et.mica.event.common.DomainEvent;
import cool.et.mica.event.common.DomainEventNameMapping;
import cool.et.mica.event.common.EventUtil;
import cool.et.mica.event.messaging.producer.MessageProducer;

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
