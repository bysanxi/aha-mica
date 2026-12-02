package com.kitaha.mica.event.consumer.common;

import com.kitaha.mica.event.messaging.consumer.MessageHandler;
import com.kitaha.mica.event.messaging.consumer.MessageSubscription;

import java.util.Set;

public interface MessageConsumerImplementation {
    MessageSubscription subscribe(String subscriberId, Set<String> channels, MessageHandler handler);
    String getId();
    void close();
}
