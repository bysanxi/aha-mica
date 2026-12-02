package com.kitaha.mica.messaging.besmq.spring.producer;

import com.kitaha.mica.messaging.besmq.spring.common.EventuateBesMQCommonConfigurationProperties;
import org.springframework.context.annotation.Bean;

public class EventuateBesMQProducerConfigurationPropertiesConfiguration extends EventuateBesMQCommonConfigurationProperties {
  @Bean
  public EventuateBesMQProducerConfigurationProperties eventuateBesMQProducerConfigurationProperties() {
    return new EventuateBesMQProducerConfigurationProperties();
  }
}
