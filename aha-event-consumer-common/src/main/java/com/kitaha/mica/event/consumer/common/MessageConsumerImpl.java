package com.kitaha.mica.event.consumer.common;

import com.kitaha.mica.event.messaging.common.ChannelMapping;
import com.kitaha.mica.event.messaging.common.SubscriberIdAndMessage;
import com.kitaha.mica.event.messaging.consumer.MessageConsumer;
import com.kitaha.mica.event.messaging.consumer.MessageHandler;
import com.kitaha.mica.event.messaging.consumer.MessageSubscription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public final class MessageConsumerImpl implements MessageConsumer {
  private Logger logger = LoggerFactory.getLogger(getClass());

  // This could be implemented as Around advice

  private ChannelMapping channelMapping;
  private MessageConsumerImplementation target;
  private DecoratedMessageHandlerFactory decoratedMessageHandlerFactory;

  public MessageConsumerImpl(ChannelMapping channelMapping,
                                MessageConsumerImplementation target,
                                DecoratedMessageHandlerFactory decoratedMessageHandlerFactory) {
    this.channelMapping = channelMapping;
    this.target = target;
    this.decoratedMessageHandlerFactory = decoratedMessageHandlerFactory;
  }

  @Override
  public MessageSubscription subscribe(String subscriberId, Set<String> channels, MessageHandler handler) {
    logger.info("Subscribing: subscriberId = {}, channels = {}", subscriberId, channels);

    // 给消息处理添加装饰器
    Consumer<SubscriberIdAndMessage> decoratedHandler = decoratedMessageHandlerFactory.decorate(handler);

    // 使用添加了装饰器的消息处理接收并处理消息
    MessageSubscription messageSubscription = target.subscribe(subscriberId,
            channels.stream().map(channelMapping::transform).collect(Collectors.toSet()),
            message -> decoratedHandler.accept(new SubscriberIdAndMessage(subscriberId, message)));

    logger.info("Subscribed: subscriberId = {}, channels = {}", subscriberId, channels);

    return messageSubscription;
  }

  @Override
  public String getId() {
    return target.getId();
  }

  @Override
  public void close() {
    logger.info("Closing consumer");

    target.close();

    logger.info("Closed consumer");
  }

}
