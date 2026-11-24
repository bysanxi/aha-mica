package cool.et.mica.event.consumer.common;

import cool.et.mica.event.messaging.consumer.MessageHandler;
import cool.et.mica.event.messaging.consumer.MessageSubscription;

import java.util.Set;

public interface MessageConsumerImplementation {
    MessageSubscription subscribe(String subscriberId, Set<String> channels, MessageHandler handler);
    String getId();
    void close();
}
