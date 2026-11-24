package cool.et.messaging.besmq.spring.consumer;

import cool.et.messaging.besmq.spring.common.EventuateBesMQCommonConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventuateBesMQConsumerConfigurationPropertiesConfiguration extends EventuateBesMQCommonConfigurationProperties {
  @Bean
  public EventuateBesMQConsumerConfigurationProperties eventuateBesMQConsumerConfigurationProperties() {
    return new EventuateBesMQConsumerConfigurationProperties();
  }
}
