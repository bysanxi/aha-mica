package com.kitaha.mica.event.cdc.connector.unified.pipeline.common.configuration;

import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.BinlogEntryReaderProvider;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.factory.CdcPipelineFactory;
import com.kitaha.mica.event.cdc.local.common.BinlogEntryToPublishedEventConverter;
import com.kitaha.mica.event.cdc.local.common.CdcDataPublisher;
import com.kitaha.mica.event.common.id.DatabaseIdGenerator;
import com.kitaha.mica.event.local.PublishedEvent;
import com.kitaha.mica.spring.event.common.common.jdbc.sqldialect.SqlDialectConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(SqlDialectConfiguration.class)
public class CdcPipelineFactoryConfiguration {
    @Bean("eventuateLocalСdcPipelineFactory")
    public CdcPipelineFactory<PublishedEvent> defaultCdcPipelineFactory(BinlogEntryReaderProvider binlogEntryReaderProvider,
                                                                        CdcDataPublisher<PublishedEvent> cdcDataPublisher) {

        return new CdcPipelineFactory<>("eventuate-local",
                binlogEntryReaderProvider,
                cdcDataPublisher,
                outboxId -> new BinlogEntryToPublishedEventConverter(new DatabaseIdGenerator(outboxId)));
    }
}
