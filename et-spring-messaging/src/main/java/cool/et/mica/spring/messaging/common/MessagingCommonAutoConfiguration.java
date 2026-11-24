package cool.et.mica.spring.messaging.common;

import cool.et.mica.event.messaging.common.ChannelMapping;
import cool.et.mica.event.messaging.common.DefaultChannelMapping;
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
