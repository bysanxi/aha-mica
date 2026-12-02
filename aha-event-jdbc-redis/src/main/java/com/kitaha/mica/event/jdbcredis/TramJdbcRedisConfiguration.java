package com.kitaha.mica.event.jdbcredis;

import com.kitaha.mica.event.consumer.redis.EventuateTramRedisMessageConsumerConfiguration;
import com.kitaha.mica.event.spring.messaging.producer.jdbc.TramMessageProducerJdbcConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({TramMessageProducerJdbcConfiguration.class, EventuateTramRedisMessageConsumerConfiguration.class})
public class TramJdbcRedisConfiguration {
}
