package com.kitaha.mica.event.jdbcactivemq;

import com.kitaha.mica.event.consumer.activemq.EventuateTramActiveMQMessageConsumerConfiguration;
import com.kitaha.mica.event.spring.messaging.producer.jdbc.TramMessageProducerJdbcConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({TramMessageProducerJdbcConfiguration.class, EventuateTramActiveMQMessageConsumerConfiguration.class})
public class TramJdbcActiveMQConfiguration {
}
