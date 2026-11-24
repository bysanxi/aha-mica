package cool.et.mica.event.consumer.kafka;

import cool.et.mica.event.common.json.mapper.JSonMapper;
import cool.et.mica.event.consumer.common.MessageConsumerImplementation;
import cool.et.mica.event.messaging.common.MessageImpl;
import cool.et.mica.event.messaging.consumer.MessageHandler;
import cool.et.mica.event.messaging.consumer.MessageSubscription;
import cool.et.messaging.kafka.consumer.KafkaSubscription;
import cool.et.messaging.kafka.consumer.MessageConsumerKafkaImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

public class EventuateTramKafkaMessageConsumer implements MessageConsumerImplementation {
  private Logger logger = LoggerFactory.getLogger(getClass());

  private MessageConsumerKafkaImpl messageConsumerKafka;

  public EventuateTramKafkaMessageConsumer(MessageConsumerKafkaImpl messageConsumerKafka) {
    this.messageConsumerKafka = messageConsumerKafka;
  }

  @Override
  public MessageSubscription subscribe(String subscriberId, Set<String> channels, MessageHandler handler) {
    logger.info("Subscribing: subscriberId = {}, channels = {}", subscriberId, channels);

    KafkaSubscription subscription = messageConsumerKafka.subscribe(subscriberId,
            channels, message -> handler.accept(JSonMapper.fromJson(message.getPayload(), MessageImpl.class)));

    logger.info("Subscribed: subscriberId = {}, channels = {}", subscriberId, channels);

    return subscription::close;
  }

  @Override
  public String getId() {
    return messageConsumerKafka.getId();
  }

  @Override
  public void close() {
    logger.info("Closing consumer");

    messageConsumerKafka.close();

    logger.info("Closed consumer");
  }
}
