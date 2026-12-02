package com.kitaha.mica.event.jdbckafka;

import com.kitaha.mica.event.spring.consumer.kafka.EventuateTramKafkaMessageConsumerConfiguration;
import com.kitaha.mica.event.spring.messaging.producer.jdbc.TramMessageProducerJdbcConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({TramMessageProducerJdbcConfiguration.class,
        EventuateTramKafkaMessageConsumerConfiguration.class})
public class TramJdbcKafkaConfiguration {
}
