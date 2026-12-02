package com.kitaha.mica.messaging.activemq.spring.consumer;

import com.kitaha.mica.messaging.activemq.spring.common.EventuateActiveMQCommonConfiguration;
import com.kitaha.mica.messaging.activemq.spring.common.EventuateActiveMQConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import java.util.Optional;

@Configuration
@Import(EventuateActiveMQCommonConfiguration.class)
public class MessageConsumerActiveMQConfiguration {

  @Bean
  public MessageConsumerActiveMQImpl messageConsumerActiveMQ(EventuateActiveMQConfigurationProperties eventuateActiveMQConfigurationProperties) {
    return new MessageConsumerActiveMQImpl(eventuateActiveMQConfigurationProperties.getUrl(),
            Optional.ofNullable(eventuateActiveMQConfigurationProperties.getUser()),
            Optional.ofNullable(eventuateActiveMQConfigurationProperties.getPassword()));
  }
}
