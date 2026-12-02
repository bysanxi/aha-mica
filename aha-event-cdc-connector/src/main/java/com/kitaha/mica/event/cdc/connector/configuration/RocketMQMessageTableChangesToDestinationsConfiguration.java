package com.kitaha.mica.event.cdc.connector.configuration;

import com.kitaha.mica.event.cdc.local.common.PublishingFilter;
import com.kitaha.mica.event.cdc.local.common.DataProducerFactory;
import com.kitaha.mica.event.cdc.producer.wrappers.EventuateRocketMQDataProducerWrapper;
import com.kitaha.mica.event.coordination.leadership.LeaderSelectorFactory;
import com.kitaha.mica.messaging.redis.spring.common.CommonRedisConfiguration;
import com.kitaha.mica.messaging.redis.spring.common.RedissonClients;
import com.kitaha.mica.messaging.redis.spring.leadership.RedisLeaderSelector;
import com.kitaha.mica.messaging.rocketmq.common.EventuateRocketMQConfigurationProperties;
import com.kitaha.mica.messaging.rocketmq.producer.EventuateRocketMQProducer;
import com.kitaha.mica.messaging.rocketmq.spring.common.EventuateRocketMQPropertiesConfiguration;
import com.kitaha.mica.messaging.rocketmq.spring.producer.EventuateRocketMQProducerSpringConfigurationPropertiesConfiguration;
import org.springframework.context.annotation.*;

@Configuration
@Profile("RocketMQ")
@Import({CommonRedisConfiguration.class,
        EventuateRocketMQPropertiesConfiguration.class,
        EventuateRocketMQProducerSpringConfigurationPropertiesConfiguration.class,
})
public class RocketMQMessageTableChangesToDestinationsConfiguration {
    @Bean
    public PublishingFilter rocketMQDuplicatePublishingDetector() {
        return (fileOffset, topic) -> true;
    }

    @Bean
    public DataProducerFactory rocketMQDataProducerFactory(EventuateRocketMQConfigurationProperties eventuateRocketMQConfigurationProperties) {
        return () -> new EventuateRocketMQDataProducerWrapper(new EventuateRocketMQProducer(eventuateRocketMQConfigurationProperties.getNameServerAddress()));
    }

    @Bean
    public LeaderSelectorFactory connectorLeaderSelectorFactory(RedissonClients redissonClients) {
        return (lockId, leaderId, leaderSelectedCallback, leaderRemovedCallback) ->
                new RedisLeaderSelector(redissonClients, lockId, leaderId, 10000, leaderSelectedCallback, leaderRemovedCallback);
    }
}
