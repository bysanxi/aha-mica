package cool.et.mica.event.cdc.connector.pipeline;

import cool.et.mica.event.cdc.connector.configuration.condition.EventuateLocalCondition;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.BinlogEntryReaderProvider;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.factory.CdcPipelineFactory;
import cool.et.mica.event.cdc.local.common.BinlogEntryToPublishedEventConverter;
import cool.et.mica.event.cdc.local.common.CdcDataPublisher;
import cool.et.mica.event.common.id.DatabaseIdGenerator;
import cool.et.mica.event.local.PublishedEvent;
import cool.et.mica.spring.event.common.common.jdbc.sqldialect.SqlDialectConfiguration;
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

