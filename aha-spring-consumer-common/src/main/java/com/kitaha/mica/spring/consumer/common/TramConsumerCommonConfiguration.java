package com.kitaha.mica.spring.consumer.common;

import com.kitaha.mica.event.consumer.common.DecoratedMessageHandlerFactory;
import com.kitaha.mica.event.consumer.common.MessageConsumerImpl;
import com.kitaha.mica.event.consumer.common.MessageConsumerImplementation;
import com.kitaha.mica.event.messaging.common.ChannelMapping;
import com.kitaha.mica.event.messaging.consumer.MessageConsumer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(TramConsumerBaseCommonConfiguration.class)
public class TramConsumerCommonConfiguration {

    @Bean
    public MessageConsumer messageConsumer(MessageConsumerImplementation messageConsumerImplementation,
                                           ChannelMapping channelMapping,
                                           DecoratedMessageHandlerFactory decoratedMessageHandlerFactory) {
        return new MessageConsumerImpl(channelMapping, messageConsumerImplementation, decoratedMessageHandlerFactory);
    }
}
