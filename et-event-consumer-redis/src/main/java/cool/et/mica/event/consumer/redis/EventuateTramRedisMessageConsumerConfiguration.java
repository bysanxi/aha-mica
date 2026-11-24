package cool.et.mica.event.consumer.redis;

import cool.et.mica.event.consumer.common.MessageConsumerImplementation;
import cool.et.mica.spring.consumer.common.TramConsumerCommonConfiguration;
import cool.et.messaging.redis.spring.consumer.MessageConsumerRedisConfiguration;
import cool.et.messaging.redis.spring.consumer.MessageConsumerRedisImpl;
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

