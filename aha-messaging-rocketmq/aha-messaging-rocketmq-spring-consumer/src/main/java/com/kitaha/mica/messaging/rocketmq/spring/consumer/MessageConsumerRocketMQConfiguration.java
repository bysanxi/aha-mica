package com.kitaha.mica.messaging.rocketmq.spring.consumer;

import com.kitaha.mica.messaging.rocketmq.basic.consumer.EventuateRocketMQConsumerConfigurationProperties;
import com.kitaha.mica.messaging.rocketmq.basic.consumer.RocketMQConsumerFactory;
import com.kitaha.mica.messaging.rocketmq.common.EventuateRocketMQConfigurationProperties;
import com.kitaha.mica.messaging.rocketmq.consumer.MessageConsumerRocketMQImpl;
import com.kitaha.mica.messaging.rocketmq.spring.basic.consumer.EventuateRocketMQConsumerSpringConfigurationPropertiesConfiguration;
import com.kitaha.mica.messaging.rocketmq.spring.common.EventuateRocketMQPropertiesConfiguration;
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
