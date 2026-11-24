package cool.et.mica.event.jdbcrocketmq;

import cool.et.mica.event.spring.consumer.rocketmq.EventuateTramRocketMQMessageConsumerConfiguration;
import cool.et.mica.event.spring.messaging.producer.jdbc.TramMessageProducerJdbcConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({TramMessageProducerJdbcConfiguration.class,
        EventuateTramRocketMQMessageConsumerConfiguration.class})
public class JdbcRocketMQConfiguration {
}
