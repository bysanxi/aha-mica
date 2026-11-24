package cool.et.mica.spring.event.common;

import cool.et.mica.event.common.DefaultDomainEventNameMapping;
import cool.et.mica.event.common.DomainEventNameMapping;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnMissingBean(DomainEventNameMapping.class)
public class EventCommonAutoConfiguration {

    @Bean
    public DomainEventNameMapping domainEventNameMapping() {
        return new DefaultDomainEventNameMapping();
    }

}
