package cool.et.mica.event.messaging.consumer;

import cool.et.mica.event.messaging.common.Message;

import java.util.function.Consumer;

public interface MessageHandler extends Consumer<Message> {
}
