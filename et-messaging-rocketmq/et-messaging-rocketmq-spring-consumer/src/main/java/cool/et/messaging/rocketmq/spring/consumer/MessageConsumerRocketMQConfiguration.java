package cool.et.messaging.rocketmq.spring.consumer;

import cool.et.messaging.rocketmq.basic.consumer.EventuateRocketMQConsumerConfigurationProperties;
import cool.et.messaging.rocketmq.basic.consumer.RocketMQConsumerFactory;
import cool.et.messaging.rocketmq.common.EventuateRocketMQConfigurationProperties;
import cool.et.messaging.rocketmq.consumer.MessageConsumerRocketMQImpl;
import cool.et.messaging.rocketmq.spring.basic.consumer.EventuateRocketMQConsumerSpringConfigurationPropertiesConfiguration;
import cool.et.messaging.rocketmq.spring.common.EventuateRocketMQPropertiesConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({EventuateRocketMQPropertiesConfiguration.class, EventuateRocketMQConsumerSpringConfigurationPropertiesConfiguration.class})
public class MessageConsumerRocketMQConfiguration {

  @Bean
  public MessageConsumerRocketMQImpl messageConsumerRocketMQ(EventuateRocketMQConfigurationProperties props, //
                                                             EventuateRocketMQConsumerConfigurationProperties eventuateRocketMQConsumerConfigurationProperties, //
                                                             RocketMQConsumerFactory rocketMQConsumerFactory) {
    return new MessageConsumerRocketMQImpl(props.getNameServerAddress(), eventuateRocketMQConsumerConfigurationProperties, rocketMQConsumerFactory);
  }
}
