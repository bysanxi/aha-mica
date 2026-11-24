package cool.et.mica.event.cdc.connector.unified.pipeline.common.configuration;

import cool.et.mica.event.cdc.connector.unified.pipeline.common.BinlogEntryReaderProvider;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.factory.CdcPipelineFactory;
import cool.et.mica.event.cdc.local.common.BinlogEntryToPublishedEventConverter;
import cool.et.mica.event.cdc.local.common.CdcDataPublisher;
import cool.et.mica.event.common.id.DatabaseIdGenerator;
import cool.et.mica.event.local.PublishedEvent;
import cool.et.mica.spring.event.common.common.jdbc.sqldialect.SqlDialectConfiguration;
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
