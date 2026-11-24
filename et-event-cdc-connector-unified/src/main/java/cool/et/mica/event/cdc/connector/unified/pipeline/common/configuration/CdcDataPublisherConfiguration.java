package cool.et.mica.event.cdc.connector.unified.pipeline.common.configuration;

import cool.et.mica.event.cdc.local.common.CdcDataPublisher;
import cool.et.mica.event.cdc.local.common.PublishedEventPublishingStrategy;
import cool.et.mica.event.cdc.local.common.PublishingFilter;
import cool.et.mica.event.cdc.producer.wrappers.DataProducerFactory;
import cool.et.mica.event.local.PublishedEvent;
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
