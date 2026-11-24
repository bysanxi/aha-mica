package cool.et.mica.event.cdc.connector.configuration;

import cool.et.mica.event.cdc.local.common.PublishingFilter;
import cool.et.mica.event.cdc.producer.wrappers.DataProducerFactory;
import cool.et.mica.event.cdc.producer.wrappers.EventuateActiveMQDataProducerWrapper;
import cool.et.messaging.activemq.spring.common.EventuateActiveMQCommonConfiguration;
import cool.et.messaging.activemq.spring.common.EventuateActiveMQConfigurationProperties;
import cool.et.messaging.activemq.spring.producer.EventuateActiveMQProducer;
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

