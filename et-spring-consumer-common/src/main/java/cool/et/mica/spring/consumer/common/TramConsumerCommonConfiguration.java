package cool.et.mica.spring.consumer.common;

import cool.et.mica.event.consumer.common.DecoratedMessageHandlerFactory;
import cool.et.mica.event.consumer.common.MessageConsumerImpl;
import cool.et.mica.event.consumer.common.MessageConsumerImplementation;
import cool.et.mica.event.messaging.common.ChannelMapping;
import cool.et.mica.event.messaging.consumer.MessageConsumer;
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
