package cool.et.messaging.activemq.spring.consumer;

import java.util.function.Consumer;

public interface ActiveMQMessageHandler extends Consumer<ActiveMQMessage> {
}
