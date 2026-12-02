package com.kitaha.mica.event.messaging.producer.common;

import com.kitaha.mica.event.messaging.common.Message;

public interface MessageProducerImplementation {

    void send(Message message);

    default void setMessageIdIfNecessary(Message message) {
        //do nothing by default
    }

    default void withContext(Runnable runnable) {
        runnable.run();
    }
}
