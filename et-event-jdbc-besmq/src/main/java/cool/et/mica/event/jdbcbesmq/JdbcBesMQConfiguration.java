package cool.et.mica.event.jdbcbesmq;

import cool.et.mica.event.consumer.besmq.EventuateTramBesMQMessageConsumerConfiguration;
import cool.et.mica.event.spring.messaging.producer.jdbc.TramMessageProducerJdbcConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({TramMessageProducerJdbcConfiguration.class,
        EventuateTramBesMQMessageConsumerConfiguration.class})
public class JdbcBesMQConfiguration {
}
