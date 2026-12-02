package com.kitaha.mica.event.cdc.connector.configuration;

import com.kitaha.mica.event.cdc.local.common.PublishingFilter;
import com.kitaha.mica.event.cdc.local.common.DataProducerFactory;
import com.kitaha.mica.event.cdc.producer.wrappers.EventuateKafkaDataProducerWrapper;
import com.kitaha.mica.event.coordination.leadership.LeaderSelectorFactory;
import com.kitaha.mica.messaging.kafka.common.EventuateKafkaConfigurationProperties;
import com.kitaha.mica.messaging.kafka.producer.EventuateKafkaProducer;
import com.kitaha.mica.messaging.kafka.producer.EventuateKafkaProducerConfigurationProperties;
import com.kitaha.mica.messaging.kafka.spring.common.EventuateKafkaPropertiesConfiguration;
import com.kitaha.mica.messaging.redis.spring.common.CommonRedisConfiguration;
import com.kitaha.mica.messaging.redis.spring.common.RedissonClients;
import com.kitaha.mica.messaging.redis.spring.leadership.RedisLeaderSelector;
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
