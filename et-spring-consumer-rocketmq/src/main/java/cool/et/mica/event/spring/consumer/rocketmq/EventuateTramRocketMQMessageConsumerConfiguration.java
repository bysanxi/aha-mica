package cool.et.mica.event.spring.consumer.rocketmq;


import cool.et.mica.event.consumer.common.MessageConsumerImplementation;
import cool.et.mica.event.consumer.rocketmq.EventuateTramRocketMQMessageConsumer;
import cool.et.mica.spring.consumer.common.TramConsumerCommonConfiguration;
import cool.et.messaging.rocketmq.consumer.MessageConsumerRocketMQImpl;
import cool.et.messaging.rocketmq.spring.consumer.MessageConsumerRocketMQConfiguration;
import cool.et.messaging.rocketmq.spring.consumer.RocketMQConsumerFactoryConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({TramConsumerCommonConfiguration.class, MessageConsumerRocketMQConfiguration.class, RocketMQConsumerFactoryConfiguration.class})
public class EventuateTramRocketMQMessageConsumerConfiguration {
    @Bean
    public MessageConsumerImplementation messageConsumerImplementation(MessageConsumerRocketMQImpl messageConsumerRocketMQ) {
        return new EventuateTramRocketMQMessageConsumer(messageConsumerRocketMQ);
    }
}
