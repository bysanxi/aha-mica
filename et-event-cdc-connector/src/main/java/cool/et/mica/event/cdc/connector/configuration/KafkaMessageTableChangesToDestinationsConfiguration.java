package cool.et.mica.event.cdc.connector.configuration;

import cool.et.mica.event.cdc.local.common.PublishingFilter;
import cool.et.mica.event.cdc.producer.wrappers.DataProducerFactory;
import cool.et.mica.event.cdc.producer.wrappers.EventuateKafkaDataProducerWrapper;
import cool.et.mica.event.coordination.leadership.LeaderSelectorFactory;
import cool.et.messaging.kafka.common.EventuateKafkaConfigurationProperties;
import cool.et.messaging.kafka.producer.EventuateKafkaProducer;
import cool.et.messaging.kafka.producer.EventuateKafkaProducerConfigurationProperties;
import cool.et.messaging.kafka.spring.common.EventuateKafkaPropertiesConfiguration;
import cool.et.messaging.redis.spring.common.CommonRedisConfiguration;
import cool.et.messaging.redis.spring.common.RedissonClients;
import cool.et.messaging.redis.spring.leadership.RedisLeaderSelector;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("Kafka")
@Import({CommonRedisConfiguration.class,
        EventuateKafkaPropertiesConfiguration.class,
        EventuateKafkaProducerConfigurationProperties.class,
})
public class KafkaMessageTableChangesToDestinationsConfiguration {
    @Bean
    public PublishingFilter kafkaMQDuplicatePublishingDetector() {
        return (fileOffset, topic) -> true;
    }

    @Bean
    public DataProducerFactory kafkaMQDataProducerFactory(EventuateKafkaConfigurationProperties eventuateKafkaConfigurationProperties, EventuateKafkaProducerConfigurationProperties eventuateKafkaProducerConfigurationProperties) {
        return () -> new EventuateKafkaDataProducerWrapper(new EventuateKafkaProducer(eventuateKafkaConfigurationProperties.getBootstrapServers(),eventuateKafkaProducerConfigurationProperties));
    }

    @Bean
    public LeaderSelectorFactory connectorLeaderSelectorFactory(RedissonClients redissonClients) {
        return (lockId, leaderId, leaderSelectedCallback, leaderRemovedCallback) ->
                new RedisLeaderSelector(redissonClients, lockId, leaderId, 10000, leaderSelectedCallback, leaderRemovedCallback);
    }
}
