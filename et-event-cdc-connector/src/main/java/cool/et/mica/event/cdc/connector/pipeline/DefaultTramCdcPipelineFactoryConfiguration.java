package cool.et.mica.event.cdc.connector.pipeline;

import cool.et.mica.event.cdc.connector.BinlogEntryToMessageConverter;
import cool.et.mica.event.cdc.connector.MessageWithDestinationPublishingStrategy;
import cool.et.mica.event.cdc.connector.configuration.condition.EventuateTramCondition;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.BinlogEntryReaderProvider;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.factory.CdcPipelineFactory;
import cool.et.mica.event.cdc.local.common.CdcDataPublisher;
import cool.et.mica.event.cdc.local.common.PublishingFilter;
import cool.et.mica.event.cdc.producer.wrappers.DataProducerFactory;
import cool.et.mica.event.common.id.DatabaseIdGenerator;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

@Configuration
@Conditional(EventuateTramCondition.class)
public class DefaultTramCdcPipelineFactoryConfiguration {
    @Bean("defaultCdcPipelineFactory")
    public CdcPipelineFactory defaultCdcPipelineFactory(DataProducerFactory dataProducerFactory,
                                                        PublishingFilter publishingFilter,
                                                        BinlogEntryReaderProvider binlogEntryReaderProvider,
                                                        MeterRegistry meterRegistry) {

        return new CdcPipelineFactory<>("eventuate-tram",
                binlogEntryReaderProvider,
                new CdcDataPublisher<>(dataProducerFactory,
                        publishingFilter,
                        new MessageWithDestinationPublishingStrategy(),
                        meterRegistry),
                outboxId -> new BinlogEntryToMessageConverter(new DatabaseIdGenerator(outboxId)));
    }
}

