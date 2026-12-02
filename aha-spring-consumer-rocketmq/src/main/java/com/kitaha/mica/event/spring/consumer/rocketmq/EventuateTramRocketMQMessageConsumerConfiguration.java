package com.kitaha.mica.event.spring.consumer.rocketmq;


import com.kitaha.mica.event.consumer.common.MessageConsumerImplementation;
import com.kitaha.mica.event.consumer.rocketmq.EventuateTramRocketMQMessageConsumer;
import com.kitaha.mica.spring.consumer.common.TramConsumerCommonConfiguration;
import com.kitaha.mica.messaging.rocketmq.consumer.MessageConsumerRocketMQImpl;
import com.kitaha.mica.messaging.rocketmq.spring.consumer.MessageConsumerRocketMQConfiguration;
import com.kitaha.mica.messaging.rocketmq.spring.consumer.RocketMQConsumerFactoryConfiguration;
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
