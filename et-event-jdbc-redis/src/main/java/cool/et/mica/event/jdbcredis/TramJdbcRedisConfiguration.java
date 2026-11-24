package cool.et.mica.event.jdbcredis;

import cool.et.mica.event.consumer.redis.EventuateTramRedisMessageConsumerConfiguration;
import cool.et.mica.event.spring.messaging.producer.jdbc.TramMessageProducerJdbcConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({TramMessageProducerJdbcConfiguration.class, EventuateTramRedisMessageConsumerConfiguration.class})
public class TramJdbcRedisConfiguration {
}
