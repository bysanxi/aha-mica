package cool.et.mica.event.consumer.rocketmq;

import cool.et.mica.event.common.json.mapper.JSonMapper;
import cool.et.mica.event.consumer.common.MessageConsumerImplementation;
import cool.et.mica.event.messaging.common.MessageImpl;
import cool.et.mica.event.messaging.consumer.MessageHandler;
import cool.et.mica.event.messaging.consumer.MessageSubscription;
import cool.et.messaging.rocketmq.consumer.MessageConsumerRocketMQImpl;
import cool.et.messaging.rocketmq.consumer.RocketMQMessage;
import cool.et.messaging.rocketmq.consumer.RocketMQMessageHandler;
import cool.et.messaging.rocketmq.consumer.RocketMQSubscription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

public class EventuateTramRocketMQMessageConsumer implements MessageConsumerImplementation {
    private Logger logger = LoggerFactory.getLogger(getClass());

    private MessageConsumerRocketMQImpl messageConsumerRocketmq;

    public EventuateTramRocketMQMessageConsumer(MessageConsumerRocketMQImpl messageConsumerRocketmq) {
        this.messageConsumerRocketmq = messageConsumerRocketmq;
    }

    @Override
    public MessageSubscription subscribe(String subscriberId, Set<String> channels, MessageHandler handler) {
        logger.info("Subscribing: subscriberId = {}, channels = {}", subscriberId, channels);

        RocketMQMessageHandler rocketMQMessageHandler = new RocketMQMessageHandler() {
            @Override
            public void accept(RocketMQMessage message) {
                handler.accept(JSonMapper.fromJson(message.getPayload(), MessageImpl.class));
            }
        };

        RocketMQSubscription subscription = messageConsumerRocketmq.subscribe(subscriberId, channels, rocketMQMessageHandler);
        logger.info("Subscribed: subscriberId = {}, channels = {}", subscriberId, channels);
        return subscription::close;
    }

    @Override
    public String getId() {
        return messageConsumerRocketmq.getId();
    }

    @Override
    public void close() {
        logger.info("Closing consumer");
        messageConsumerRocketmq.close();
        logger.info("Closed consumer");
    }
}
