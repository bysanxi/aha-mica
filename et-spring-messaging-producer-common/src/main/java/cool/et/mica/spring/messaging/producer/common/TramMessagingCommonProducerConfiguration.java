package cool.et.mica.spring.messaging.producer.common;

import cool.et.mica.event.messaging.common.ChannelMapping;
import cool.et.mica.event.messaging.common.MessageInterceptor;
import cool.et.mica.event.messaging.producer.MessageProducer;
import cool.et.mica.event.messaging.producer.common.MessageProducerImpl;
import cool.et.mica.event.messaging.producer.common.MessageProducerImplementation;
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
