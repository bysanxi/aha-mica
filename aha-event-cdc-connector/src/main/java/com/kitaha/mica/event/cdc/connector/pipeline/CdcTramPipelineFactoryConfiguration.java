package com.kitaha.mica.event.cdc.connector.pipeline;

import com.kitaha.mica.event.cdc.connector.BinlogEntryToMessageConverter;
import com.kitaha.mica.event.cdc.connector.MessageWithDestinationPublishingStrategy;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.BinlogEntryReaderProvider;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.factory.CdcPipelineFactory;
import com.kitaha.mica.event.cdc.local.common.CdcDataPublisher;
import com.kitaha.mica.event.cdc.local.common.PublishingFilter;
import com.kitaha.mica.event.cdc.local.common.DataProducerFactory;
import com.kitaha.mica.event.common.id.DatabaseIdGenerator;
import com.kitaha.mica.spring.event.common.common.jdbc.sqldialect.SqlDialectConfiguration;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(SqlDialectConfiguration.class)
public class CdcTramPipelineFactoryConfiguration {
    @Bean("eventuateTramСdcPipelineFactory")
    public CdcPipelineFactory cdcPipelineFactory(DataProducerFactory dataProducerFactory,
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
