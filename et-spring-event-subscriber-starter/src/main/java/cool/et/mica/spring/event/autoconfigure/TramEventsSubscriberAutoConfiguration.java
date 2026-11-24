package cool.et.mica.spring.event.autoconfigure;

import cool.et.mica.spring.event.subscriber.TramEventSubscriberConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ConditionalOnClass(TramEventSubscriberConfiguration.class)
@Import(TramEventSubscriberConfiguration.class)
public class TramEventsSubscriberAutoConfiguration {
}
