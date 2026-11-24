package cool.et.mica.event.consumer.activemq;

import cool.et.mica.event.consumer.common.MessageConsumerImplementation;
import cool.et.mica.spring.consumer.common.TramConsumerCommonConfiguration;
import cool.et.messaging.activemq.spring.consumer.MessageConsumerActiveMQConfiguration;
import cool.et.messaging.activemq.spring.consumer.MessageConsumerActiveMQImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({MessageConsumerActiveMQConfiguration.class, TramConsumerCommonConfiguration.class,})
public class EventuateTramActiveMQMessageConsumerConfiguration {
    @Bean
    public MessageConsumerImplementation messageConsumerImplementation(MessageConsumerActiveMQImpl messageConsumerActiveMQ) {
        return new EventuateTramActiveMQMessageConsumer(messageConsumerActiveMQ);
    }
}
