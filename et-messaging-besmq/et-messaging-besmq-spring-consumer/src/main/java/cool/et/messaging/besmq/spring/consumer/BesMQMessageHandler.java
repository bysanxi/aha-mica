package cool.et.messaging.besmq.spring.consumer;

import java.util.function.Consumer;

public interface BesMQMessageHandler extends Consumer<BesMQMessage> {
}
