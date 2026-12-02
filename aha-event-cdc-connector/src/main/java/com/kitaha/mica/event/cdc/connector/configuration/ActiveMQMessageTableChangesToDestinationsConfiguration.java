package com.kitaha.mica.event.cdc.connector.configuration;

import com.kitaha.mica.event.cdc.local.common.PublishingFilter;
import com.kitaha.mica.event.cdc.local.common.DataProducerFactory;
import com.kitaha.mica.event.cdc.producer.wrappers.EventuateActiveMQDataProducerWrapper;
import com.kitaha.mica.messaging.activemq.spring.common.EventuateActiveMQCommonConfiguration;
import com.kitaha.mica.messaging.activemq.spring.common.EventuateActiveMQConfigurationProperties;
import com.kitaha.mica.messaging.activemq.spring.producer.EventuateActiveMQProducer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;

import java.util.Optional;

@Configuration
@Profile("ActiveMQ")
@Import(EventuateActiveMQCommonConfiguration.class)
public class ActiveMQMessageTableChangesToDestinationsConfiguration {
    @Bean
    public PublishingFilter activeMQDuplicatePublishingDetector() {
        return (fileOffset, topic) -> true;
    }

    @Bean
    public DataProducerFactory activeMQDataProducerFactory(EventuateActiveMQConfigurationProperties eventuateActiveMQConfigurationProperties) {
        return () -> new EventuateActiveMQDataProducerWrapper(new EventuateActiveMQProducer(eventuateActiveMQConfigurationProperties.getUrl(),
                Optional.ofNullable(eventuateActiveMQConfigurationProperties.getUser()),
                Optional.ofNullable(eventuateActiveMQConfigurationProperties.getPassword())));
    }
}

