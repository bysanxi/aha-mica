package cool.et.mica.event.cdc.connector.configuration;

import cool.et.mica.event.cdc.local.common.PublishingFilter;
import cool.et.mica.event.cdc.producer.wrappers.DataProducerFactory;
import cool.et.mica.event.cdc.producer.wrappers.EventuateRocketMQDataProducerWrapper;
import cool.et.mica.event.coordination.leadership.LeaderSelectorFactory;
import cool.et.messaging.redis.spring.common.CommonRedisConfiguration;
import cool.et.messaging.redis.spring.common.RedissonClients;
import cool.et.messaging.redis.spring.leadership.RedisLeaderSelector;
import cool.et.messaging.rocketmq.common.EventuateRocketMQConfigurationProperties;
import cool.et.messaging.rocketmq.producer.EventuateRocketMQProducer;
import cool.et.messaging.rocketmq.spring.common.EventuateRocketMQPropertiesConfiguration;
import cool.et.messaging.rocketmq.spring.producer.EventuateRocketMQProducerSpringConfigurationPropertiesConfiguration;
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
