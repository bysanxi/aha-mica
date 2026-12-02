package com.kitaha.mica.event.publisher;


import com.kitaha.mica.event.common.DomainEvent;

import java.util.Arrays;
import java.util.List;

public class ResultWithEvents<T> {

    public final T result;
    public final List<DomainEvent> events;

    public ResultWithEvents(T result, List<DomainEvent> events) {
        this.result = result;
        this.events = events;
    }

    public ResultWithEvents(T result, DomainEvent... events) {
        this.result = result;
        this.events = Arrays.asList(events);
    }
}

