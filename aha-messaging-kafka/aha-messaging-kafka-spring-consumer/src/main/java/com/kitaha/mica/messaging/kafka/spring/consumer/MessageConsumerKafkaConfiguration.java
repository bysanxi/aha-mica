package com.kitaha.mica.messaging.kafka.spring.consumer;

import com.kitaha.mica.messaging.kafka.basic.consumer.EventuateKafkaConsumerConfigurationProperties;
import com.kitaha.mica.messaging.kafka.basic.consumer.KafkaConsumerFactory;
import com.kitaha.mica.messaging.kafka.common.EventuateKafkaConfigurationProperties;
import com.kitaha.mica.messaging.kafka.consumer.MessageConsumerKafkaImpl;
import com.kitaha.mica.messaging.kafka.consumer.OriginalTopicPartitionToSwimlaneMapping;
import com.kitaha.mica.messaging.kafka.consumer.TopicPartitionToSwimlaneMapping;
import com.kitaha.mica.messaging.kafka.spring.basic.consumer.EventuateKafkaConsumerSpringConfigurationPropertiesConfiguration;
import com.kitaha.mica.messaging.kafka.spring.common.EventuateKafkaPropertiesConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({EventuateKafkaPropertiesConfiguration.class, EventuateKafkaConsumerSpringConfigurationPropertiesConfiguration.class})
public class MessageConsumerKafkaConfiguration {

  @Autowired(required=false)
  private TopicPartitionToSwimlaneMapping partitionToSwimLaneMapping = new OriginalTopicPartitionToSwimlaneMapping();

  @Bean
  public MessageConsumerKafkaImpl messageConsumerKafka(EventuateKafkaConfigurationProperties props,
                                                       EventuateKafkaConsumerConfigurationProperties eventuateKafkaConsumerConfigurationProperties,
                                                       KafkaConsumerFactory kafkaConsumerFactory) {
    return new MessageConsumerKafkaImpl(props.getBootstrapServers(), eventuateKafkaConsumerConfigurationProperties, kafkaConsumerFactory, partitionToSwimLaneMapping);
  }
}
