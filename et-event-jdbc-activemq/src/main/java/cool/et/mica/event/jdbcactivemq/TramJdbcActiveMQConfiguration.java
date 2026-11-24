package cool.et.mica.event.jdbcactivemq;

import cool.et.mica.event.consumer.activemq.EventuateTramActiveMQMessageConsumerConfiguration;
import cool.et.mica.event.spring.messaging.producer.jdbc.TramMessageProducerJdbcConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({TramMessageProducerJdbcConfiguration.class, EventuateTramActiveMQMessageConsumerConfiguration.class})
public class TramJdbcActiveMQConfiguration {
}
