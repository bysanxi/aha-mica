package cool.et.mica.spring.event.autoconfigure;

import cool.et.mica.spring.event.publisher.EventPublisherConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ConditionalOnClass(EventPublisherConfiguration.class)
@Import(EventPublisherConfiguration.class)
public class TramEventsPublisherAutoConfiguration {
}
