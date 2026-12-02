package com.kitaha.mica.spring.event.autoconfigure;

import com.kitaha.mica.spring.event.subscriber.TramEventSubscriberConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ConditionalOnClass(TramEventSubscriberConfiguration.class)
@Import(TramEventSubscriberConfiguration.class)
public class TramEventsSubscriberAutoConfiguration {
}
