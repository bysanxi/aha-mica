package com.kitaha.mica.event.cdc.connector.pipeline;

import com.kitaha.mica.event.cdc.local.common.CdcDataPublisher;
import com.kitaha.mica.event.cdc.local.common.PublishingFilter;
import com.kitaha.mica.event.cdc.local.common.DataProducerFactory;
import com.kitaha.mica.event.local.PublishedEvent;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CdcDataPublisherConfiguration {

    @Bean
    public CdcDataPublisher<PublishedEvent> cdcDataPublisher(DataProducerFactory dataProducerFactory,
                                                             PublishingFilter publishingFilter,
                                                             MeterRegistry meterRegistry) {

        return new CdcDataPublisher<>(dataProducerFactory,
                publishingFilter,
                new PublishedEventPublishingStrategy(),
                meterRegistry);
    }
}
