package com.kitaha.mica.event.consumer.redis;

import com.kitaha.mica.event.consumer.common.MessageConsumerImplementation;
import com.kitaha.mica.spring.consumer.common.TramConsumerCommonConfiguration;
import com.kitaha.mica.messaging.redis.spring.consumer.MessageConsumerRedisConfiguration;
import com.kitaha.mica.messaging.redis.spring.consumer.MessageConsumerRedisImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({MessageConsumerRedisConfiguration.class, TramConsumerCommonConfiguration.class,})
public class EventuateTramRedisMessageConsumerConfiguration {
    @Bean
    public MessageConsumerImplementation messageConsumerImplementation(MessageConsumerRedisImpl messageConsumerRedis) {
        return new EventuateTramRedisMessageConsumer(messageConsumerRedis);
    }
}

