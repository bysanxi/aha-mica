package com.kitaha.mica.spring.messaging.common;

import com.kitaha.mica.event.messaging.common.ChannelMapping;
import com.kitaha.mica.event.messaging.common.DefaultChannelMapping;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MessagingCommonAutoConfiguration {

    @ConditionalOnMissingBean(ChannelMapping.class)
    @Bean
    public ChannelMapping channelMapping() {
        return new DefaultChannelMapping.DefaultChannelMappingBuilder().build();
    }
}
