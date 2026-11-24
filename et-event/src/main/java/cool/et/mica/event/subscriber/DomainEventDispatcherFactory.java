package cool.et.mica.event.subscriber;


import cool.et.mica.event.common.DomainEventNameMapping;
import cool.et.mica.event.messaging.consumer.MessageConsumer;

public class DomainEventDispatcherFactory {

    protected MessageConsumer messageConsumer;
    protected DomainEventNameMapping domainEventNameMapping;

    public DomainEventDispatcherFactory(MessageConsumer messageConsumer, DomainEventNameMapping domainEventNameMapping) {
        this.messageConsumer = messageConsumer;
        this.domainEventNameMapping = domainEventNameMapping;
    }

  public DomainEventDispatcher make(String eventDispatcherId, DomainEventHandlers domainEventHandlers) {
    return new DomainEventDispatcher(eventDispatcherId, domainEventHandlers, messageConsumer, domainEventNameMapping);
  }
}
