package com.kitaha.mica.event.cdc.local.common;

import java.util.concurrent.CompletableFuture;

public interface DataProducer {
    CompletableFuture<?> send(String topic, String key, String body);
    void close();
}
