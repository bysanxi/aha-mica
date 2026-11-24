package cool.et.mica.event.cdc.connector.configuration;

import cool.et.mica.event.cdc.connector.CdcReaderController;
import cool.et.mica.event.cdc.connector.MessageWithDestination;
import cool.et.mica.event.cdc.connector.MessageWithDestinationPublishingStrategy;
import cool.et.mica.event.cdc.connector.configuration.condition.EventuateLocalCondition;
import cool.et.mica.event.cdc.connector.configuration.condition.EventuateTramCondition;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.BinlogEntryReaderProvider;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.DefaultSourceTableNameResolver;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.health.BinlogEntryReaderHealthCheck;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.health.CdcDataPublisherHealthCheck;
import cool.et.mica.event.cdc.local.common.CdcDataPublisher;
import cool.et.mica.event.cdc.local.common.EventuateConfigurationProperties;
import cool.et.mica.event.cdc.local.common.PublishingStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommonMessageTableChangesToDestinationsConfiguration {

    @Bean
    public CdcReaderController cdcReaderController(BinlogEntryReaderProvider binlogEntryReaderProvider) {
        return new CdcReaderController(binlogEntryReaderProvider);
    }

    @Bean
    public BinlogEntryReaderHealthCheck binlogEntryReaderHealthCheck(BinlogEntryReaderProvider binlogEntryReaderProvider) {
        return new BinlogEntryReaderHealthCheck(binlogEntryReaderProvider);
    }

    @Bean
    public CdcDataPublisherHealthCheck cdcDataPublisherHealthCheck(CdcDataPublisher cdcDataPublisher) {
        return new CdcDataPublisherHealthCheck(cdcDataPublisher);
    }

    @Bean
    @Conditional(EventuateTramCondition.class)
    public DefaultSourceTableNameResolver eventuateTramDefaultSourceTableNameResolver() {
        return pipelineType -> {
            if ("eventuate-tram".equals(pipelineType) || "default".equals(pipelineType)) return "message";
            if ("eventuate-local".equals(pipelineType)) return "events";

            throw new RuntimeException(String.format("Unknown pipeline type '%s'", pipelineType));
        };
    }

    @Bean
    @Conditional(EventuateLocalCondition.class)
    public DefaultSourceTableNameResolver eventuateLocalDefaultSourceTableNameResolver() {
        return pipelineType -> {
            if ("eventuate-tram".equals(pipelineType)) return "message";
            if ("eventuate-local".equals(pipelineType) || "default".equals(pipelineType)) return "events";

            throw new RuntimeException(String.format("Unknown pipeline type '%s'", pipelineType));
        };
    }

    @Bean
    public BinlogEntryReaderProvider dbClientProvider() {
        return new BinlogEntryReaderProvider();
    }

    @Bean
    public EventuateConfigurationProperties eventuateConfigurationProperties() {
        return new EventuateConfigurationProperties();
    }

    @Bean
    public PublishingStrategy<MessageWithDestination> publishingStrategy() {
        return new MessageWithDestinationPublishingStrategy();
    }
}

