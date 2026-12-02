package com.kitaha.mica.event.spring.consumer.kafka;

import com.kitaha.mica.event.consumer.common.MessageConsumerImplementation;
import com.kitaha.mica.event.consumer.kafka.EventuateTramKafkaMessageConsumer;
import com.kitaha.mica.spring.consumer.common.TramConsumerCommonConfiguration;
import com.kitaha.mica.messaging.kafka.consumer.MessageConsumerKafkaImpl;
import com.kitaha.mica.messaging.kafka.spring.consumer.KafkaConsumerFactoryConfiguration;
import com.kitaha.mica.messaging.kafka.spring.consumer.MessageConsumerKafkaConfiguration;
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
