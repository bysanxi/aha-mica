package cool.et.messaging.besmq.spring.producer;

import cool.et.messaging.besmq.spring.common.EventuateBesMQCommonConfigurationProperties;
import org.springframework.context.annotation.Bean;

public class EventuateBesMQProducerConfigurationPropertiesConfiguration extends EventuateBesMQCommonConfigurationProperties {
  @Bean
  public EventuateBesMQProducerConfigurationProperties eventuateBesMQProducerConfigurationProperties() {
    return new EventuateBesMQProducerConfigurationProperties();
  }
}
