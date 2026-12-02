package com.kitaha.mica.event.subscriber;


import com.kitaha.mica.event.common.DomainEvent;
import com.kitaha.mica.event.messaging.common.Message;

public interface DomainEventEnvelope<T extends DomainEvent> {
    String getAggregateId();
    Message getMessage();
    String getAggregateType();
    String getEventId();

    T getEvent();
}

