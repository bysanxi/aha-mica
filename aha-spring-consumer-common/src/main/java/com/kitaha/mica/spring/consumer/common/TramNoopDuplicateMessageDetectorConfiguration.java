package com.kitaha.mica.spring.consumer.common;

import com.kitaha.mica.event.consumer.common.DuplicateMessageDetector;
import com.kitaha.mica.event.consumer.common.NoopDuplicateMessageDetector;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TramNoopDuplicateMessageDetectorConfiguration {

    @Bean
    public DuplicateMessageDetector duplicateMessageDetector() {
        return new NoopDuplicateMessageDetector();
    }
}
