package com.kitaha.mica.messaging.rocketmq.consumer;

import com.kitaha.mica.messaging.common.partitionmanagement.CommonMessageConsumer;
import com.kitaha.mica.messaging.rocketmq.basic.consumer.EventuateRocketMQConsumer;
import com.kitaha.mica.messaging.rocketmq.basic.consumer.EventuateRocketMQConsumerConfigurationProperties;
import com.kitaha.mica.messaging.rocketmq.basic.consumer.EventuateRocketMQConsumerMessageHandler;
import com.kitaha.mica.messaging.rocketmq.basic.consumer.RocketMQConsumerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class MessageConsumerRocketMQImpl implements CommonMessageConsumer {

  private final Logger logger = LoggerFactory.getLogger(getClass());

  private final String id = UUID.randomUUID().toString();

  private final String bootstrapServers;
  private final List<EventuateRocketMQConsumer> consumers = new ArrayList<>();
  private final EventuateRocketMQConsumerConfigurationProperties eventuateRocketMQConsumerConfigurationProperties;
  private final RocketMQConsumerFactory rocketMQConsumerFactory;

  public MessageConsumerRocketMQImpl(String bootstrapServers,
                                     EventuateRocketMQConsumerConfigurationProperties eventuateRocketMQConsumerConfigurationProperties,//
                                     RocketMQConsumerFactory rocketMQConsumerFactory) {
    this.bootstrapServers = bootstrapServers;
    this.eventuateRocketMQConsumerConfigurationProperties = eventuateRocketMQConsumerConfigurationProperties;
    this.rocketMQConsumerFactory = rocketMQConsumerFactory;
  }

  public RocketMQSubscription subscribe(String subscriberId, Set<String> channels, RocketMQMessageHandler handler) {

    EventuateRocketMQConsumerMessageHandler wrapperHandler = (messageExt) -> {
      String body = new String(messageExt.getBody());
      RocketMQMessage msg = new RocketMQMessage(body);
      handler.accept(msg);
    };

    EventuateRocketMQConsumer rc = new EventuateRocketMQConsumer(
            subscriberId,
            wrapperHandler,
            channels,
            bootstrapServers,
            eventuateRocketMQConsumerConfigurationProperties,
            rocketMQConsumerFactory);

    consumers.add(rc);

    rc.start();

    return new RocketMQSubscription(() -> {
      rc.stop();
      consumers.remove(rc);
    });
  }

  @Override
  public void close() {
    consumers.forEach(EventuateRocketMQConsumer::stop);
  }

  public String getId() {
    return id;
  }
}
