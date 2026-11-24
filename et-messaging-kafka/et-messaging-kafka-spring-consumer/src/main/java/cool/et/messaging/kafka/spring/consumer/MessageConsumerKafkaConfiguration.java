package cool.et.messaging.kafka.spring.consumer;

import cool.et.messaging.kafka.basic.consumer.EventuateKafkaConsumerConfigurationProperties;
import cool.et.messaging.kafka.basic.consumer.KafkaConsumerFactory;
import cool.et.messaging.kafka.common.EventuateKafkaConfigurationProperties;
import cool.et.messaging.kafka.consumer.MessageConsumerKafkaImpl;
import cool.et.messaging.kafka.consumer.OriginalTopicPartitionToSwimlaneMapping;
import cool.et.messaging.kafka.consumer.TopicPartitionToSwimlaneMapping;
import cool.et.messaging.kafka.spring.basic.consumer.EventuateKafkaConsumerSpringConfigurationPropertiesConfiguration;
import cool.et.messaging.kafka.spring.common.EventuateKafkaPropertiesConfiguration;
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
