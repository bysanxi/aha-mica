package com.kitaha.mica.event.consumer.besmq;

import com.kitaha.mica.event.consumer.common.MessageConsumerImplementation;
import com.kitaha.mica.spring.consumer.common.TramConsumerCommonConfiguration;
import com.kitaha.mica.messaging.besmq.spring.consumer.MessageConsumerBesMQConfiguration;
import com.kitaha.mica.messaging.besmq.spring.consumer.MessageConsumerBesMQImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({MessageConsumerBesMQConfiguration.class, TramConsumerCommonConfiguration.class,})
public class EventuateTramBesMQMessageConsumerConfiguration {
    @Bean
    public MessageConsumerImplementation messageConsumerImplementation(MessageConsumerBesMQImpl messageConsumerBesMQ) {
        return new EventuateTramBesMQMessageConsumer(messageConsumerBesMQ);
    }
}
