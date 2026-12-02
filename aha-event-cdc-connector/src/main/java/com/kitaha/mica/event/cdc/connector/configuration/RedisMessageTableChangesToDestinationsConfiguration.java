package com.kitaha.mica.event.cdc.connector.configuration;

import com.kitaha.mica.event.cdc.local.common.PublishingFilter;
import com.kitaha.mica.event.cdc.local.common.DataProducerFactory;
import com.kitaha.mica.event.cdc.producer.wrappers.EventuateRedisDataProducerWrapper;
import com.kitaha.mica.event.coordination.leadership.LeaderSelectorFactory;
import com.kitaha.mica.messaging.redis.spring.common.CommonRedisConfiguration;
import com.kitaha.mica.messaging.redis.spring.common.RedisConfigurationProperties;
import com.kitaha.mica.messaging.redis.spring.common.RedissonClients;
import com.kitaha.mica.messaging.redis.spring.leadership.RedisLeaderSelector;
import com.kitaha.mica.messaging.redis.spring.producer.EventuateRedisProducer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.RedisTemplate;

@Configuration
@Import(CommonRedisConfiguration.class)
@Profile("Redis")
public class RedisMessageTableChangesToDestinationsConfiguration {
    @Bean
    public PublishingFilter redisDuplicatePublishingDetector() {
        return (fileOffset, topic) -> true;
    }

    @Bean
    public DataProducerFactory redisDataProducerFactory(RedisTemplate<String, String> redisTemplate,
                                                        RedisConfigurationProperties redisConfigurationProperties) {
        return () -> new EventuateRedisDataProducerWrapper(new EventuateRedisProducer(redisTemplate, redisConfigurationProperties.getPartitions()));
    }

    @Bean
    public LeaderSelectorFactory connectorLeaderSelectorFactory(RedissonClients redissonClients) {
        return (lockId, leaderId, leaderSelectedCallback, leaderRemovedCallback) ->
                new RedisLeaderSelector(redissonClients, lockId, leaderId, 10000, leaderSelectedCallback, leaderRemovedCallback);
    }
}
