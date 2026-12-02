package com.kitaha.mica.event.jdbcrocketmq;

import com.kitaha.mica.event.spring.consumer.rocketmq.EventuateTramRocketMQMessageConsumerConfiguration;
import com.kitaha.mica.event.spring.messaging.producer.jdbc.TramMessageProducerJdbcConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({TramMessageProducerJdbcConfiguration.class,
        EventuateTramRocketMQMessageConsumerConfiguration.class})
public class JdbcRocketMQConfiguration {
}
