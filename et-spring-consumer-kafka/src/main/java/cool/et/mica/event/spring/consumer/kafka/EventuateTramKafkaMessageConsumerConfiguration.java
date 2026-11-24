package cool.et.mica.event.spring.consumer.kafka;

import cool.et.mica.event.consumer.common.MessageConsumerImplementation;
import cool.et.mica.event.consumer.kafka.EventuateTramKafkaMessageConsumer;
import cool.et.mica.spring.consumer.common.TramConsumerCommonConfiguration;
import cool.et.messaging.kafka.consumer.MessageConsumerKafkaImpl;
import cool.et.messaging.kafka.spring.consumer.KafkaConsumerFactoryConfiguration;
import cool.et.messaging.kafka.spring.consumer.MessageConsumerKafkaConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({TramConsumerCommonConfiguration.class, MessageConsumerKafkaConfiguration.class, KafkaConsumerFactoryConfiguration.class})
public class EventuateTramKafkaMessageConsumerConfiguration {

  @Bean
  public MessageConsumerImplementation messageConsumerImplementation(MessageConsumerKafkaImpl messageConsumerKafka) {
    return new EventuateTramKafkaMessageConsumer(messageConsumerKafka);
  }
}
