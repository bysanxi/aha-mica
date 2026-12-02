package com.kitaha.mica.event.subscriber;

import com.kitaha.mica.event.common.DomainEvent;
import com.kitaha.mica.event.common.DomainEventNameMapping;
import com.kitaha.mica.event.common.EventMessageHeaders;
import com.kitaha.mica.event.common.json.mapper.JSonMapper;
import com.kitaha.mica.event.messaging.common.Message;
import com.kitaha.mica.event.messaging.consumer.MessageConsumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.annotation.PostConstruct;
import java.util.Optional;

public class DomainEventDispatcher {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final String eventDispatcherId;
    private final DomainEventHandlers domainEventHandlers;
    private final MessageConsumer messageConsumer;

    private final DomainEventNameMapping domainEventNameMapping;

    public DomainEventDispatcher(String eventDispatcherId, DomainEventHandlers domainEventHandlers, MessageConsumer messageConsumer, DomainEventNameMapping domainEventNameMapping) {
        this.eventDispatcherId = eventDispatcherId;
        this.domainEventHandlers = domainEventHandlers;
        this.messageConsumer = messageConsumer;
        this.domainEventNameMapping = domainEventNameMapping;
    }

    @PostConstruct
    public void initialize() {
        logger.info("Initializing domain event dispatcher");
        messageConsumer.subscribe(eventDispatcherId, domainEventHandlers.getAggregateTypesAndEvents(), this::messageHandler);
        logger.info("Initialized domain event dispatcher");
    }

    public void messageHandler(Message message) {
        String aggregateType = message.getRequiredHeader(EventMessageHeaders.AGGREGATE_TYPE);

        message.setHeader(EventMessageHeaders.EVENT_TYPE,
                domainEventNameMapping.externalEventTypeToEventClassName(aggregateType, message.getRequiredHeader(EventMessageHeaders.EVENT_TYPE)));

        Optional<DomainEventHandler> handler = domainEventHandlers.findTargetMethod(message);

        if (handler.isEmpty()) {
            return;
        }

        DomainEvent param = JSonMapper.fromJson(message.getPayload(), handler.get().getEventClass());

        handler.get().invoke(new DomainEventEnvelopeImpl<>(message,
                aggregateType,
                message.getRequiredHeader(EventMessageHeaders.AGGREGATE_ID),
                message.getRequiredHeader(Message.ID),
                param));

    }


}

