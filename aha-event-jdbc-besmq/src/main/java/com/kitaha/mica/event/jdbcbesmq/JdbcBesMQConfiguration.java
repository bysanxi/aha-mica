package com.kitaha.mica.event.jdbcbesmq;

import com.kitaha.mica.event.consumer.besmq.EventuateTramBesMQMessageConsumerConfiguration;
import com.kitaha.mica.event.spring.messaging.producer.jdbc.TramMessageProducerJdbcConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({TramMessageProducerJdbcConfiguration.class,
        EventuateTramBesMQMessageConsumerConfiguration.class})
public class JdbcBesMQConfiguration {
}
