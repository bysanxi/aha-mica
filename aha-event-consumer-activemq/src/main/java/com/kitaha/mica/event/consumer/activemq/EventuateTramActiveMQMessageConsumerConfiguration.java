package com.kitaha.mica.event.consumer.activemq;

import com.kitaha.mica.event.consumer.common.MessageConsumerImplementation;
import com.kitaha.mica.spring.consumer.common.TramConsumerCommonConfiguration;
import com.kitaha.mica.messaging.activemq.spring.consumer.MessageConsumerActiveMQConfiguration;
import com.kitaha.mica.messaging.activemq.spring.consumer.MessageConsumerActiveMQImpl;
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
