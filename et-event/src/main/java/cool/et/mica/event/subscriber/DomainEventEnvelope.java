package cool.et.mica.event.subscriber;


import cool.et.mica.event.common.DomainEvent;
import cool.et.mica.event.messaging.common.Message;

public interface DomainEventEnvelope<T extends DomainEvent> {
    String getAggregateId();
    Message getMessage();
    String getAggregateType();
    String getEventId();

    T getEvent();
}

