package cool.et.mica.spring.consumer.common;

import cool.et.mica.event.consumer.common.DuplicateMessageDetector;
import cool.et.mica.event.consumer.common.NoopDuplicateMessageDetector;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TramNoopDuplicateMessageDetectorConfiguration {

    @Bean
    public DuplicateMessageDetector duplicateMessageDetector() {
        return new NoopDuplicateMessageDetector();
    }
}
