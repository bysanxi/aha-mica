package com.kitaha.mica.event.messaging.consumer;

import com.kitaha.mica.event.messaging.common.Message;

import java.util.function.Consumer;

public interface MessageHandler extends Consumer<Message> {
}
