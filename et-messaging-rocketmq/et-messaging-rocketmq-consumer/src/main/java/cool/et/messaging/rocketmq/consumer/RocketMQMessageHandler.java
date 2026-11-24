package cool.et.messaging.rocketmq.consumer;

import java.util.function.Consumer;

public interface RocketMQMessageHandler extends Consumer<RocketMQMessage> {

}
