package com.kitaha.mica.messaging.rocketmq.spring.common;

import com.kitaha.mica.messaging.rocketmq.common.EventuateRocketMQConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class EventuateRocketMQPropertiesConfiguration {

    @Bean
    public EventuateRocketMQConfigurationProperties eventuateRocketMQConfigurationProperties(Environment environment) {
        return new EventuateRocketMQConfigurationProperties();
    }
}
