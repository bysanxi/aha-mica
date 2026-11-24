package cool.et.mica.event.cdc.connector.configuration;

import cool.et.mica.event.cdc.local.common.PublishingFilter;
import cool.et.mica.event.cdc.producer.wrappers.DataProducerFactory;
import cool.et.mica.event.cdc.producer.wrappers.EventuateRabbitMQDataProducerWrapper;
import cool.et.messaging.rabbitmq.spring.producer.EventuateRabbitMQProducer;
import cool.et.messaging.rabbitmq.spring.producer.EventuateRabbitMQProducerConfigurationProperties;
import cool.et.messaging.rabbitmq.spring.producer.EventuateRabbitMQProducerConfigurationPropertiesConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("RabbitMQ")
@Import(EventuateRabbitMQProducerConfigurationPropertiesConfiguration.class)
public class RabbitMQMessageTableChangesToDestinationsConfiguration {
    @Bean
    public PublishingFilter rabbitMQDuplicatePublishingDetector() {
        return (fileOffset, topic) -> true;
    }

    @Bean
    public DataProducerFactory rabbitMQDataProducerFactory(EventuateRabbitMQProducerConfigurationProperties properties) {
        return () -> new EventuateRabbitMQDataProducerWrapper(new EventuateRabbitMQProducer(properties.getBrokerAddresses(), properties.getUsername(), properties.getPassword()));
    }
}
