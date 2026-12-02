package com.kitaha.mica.spring.messaging.producer.common;

import com.kitaha.mica.event.messaging.common.ChannelMapping;
import com.kitaha.mica.event.messaging.common.MessageInterceptor;
import com.kitaha.mica.event.messaging.producer.MessageProducer;
import com.kitaha.mica.event.messaging.producer.common.MessageProducerImpl;
import com.kitaha.mica.event.messaging.producer.common.MessageProducerImplementation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TramMessagingCommonProducerConfiguration {

    @Autowired(required=false)
    private MessageInterceptor[] messageInterceptors = new MessageInterceptor[0];

    @Bean
    public MessageProducer messageProducer(ChannelMapping channelMapping, MessageProducerImplementation implementation) {
        return new MessageProducerImpl(messageInterceptors, channelMapping, implementation);
    }
}
