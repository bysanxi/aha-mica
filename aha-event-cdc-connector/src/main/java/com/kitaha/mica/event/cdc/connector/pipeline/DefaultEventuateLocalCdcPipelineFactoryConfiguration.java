package com.kitaha.mica.event.cdc.connector.pipeline;

import com.kitaha.mica.event.cdc.connector.configuration.condition.EventuateLocalCondition;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.BinlogEntryReaderProvider;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.factory.CdcPipelineFactory;
import com.kitaha.mica.event.cdc.local.common.BinlogEntryToPublishedEventConverter;
import com.kitaha.mica.event.cdc.local.common.CdcDataPublisher;
import com.kitaha.mica.event.common.id.DatabaseIdGenerator;
import com.kitaha.mica.event.local.PublishedEvent;
import com.kitaha.mica.spring.event.common.common.jdbc.sqldialect.SqlDialectConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Conditional(EventuateLocalCondition.class)
@Import(SqlDialectConfiguration.class)
public class DefaultEventuateLocalCdcPipelineFactoryConfiguration {
    @Bean("defaultCdcPipelineFactory")
    public CdcPipelineFactory<PublishedEvent> defaultCdcPipelineFactory(BinlogEntryReaderProvider binlogEntryReaderProvider,
                                                                        CdcDataPublisher<PublishedEvent> cdcDataPublisher) {

        return new CdcPipelineFactory<>("eventuate-local",
                binlogEntryReaderProvider,
                cdcDataPublisher,
                outboxId -> new BinlogEntryToPublishedEventConverter(new DatabaseIdGenerator(outboxId)));
    }
}

