package com.kitaha.mica.event.cdc.connector.configuration;

import com.kitaha.mica.event.cdc.connector.CdcReaderController;
import com.kitaha.mica.event.cdc.connector.MessageWithDestination;
import com.kitaha.mica.event.cdc.connector.MessageWithDestinationPublishingStrategy;
import com.kitaha.mica.event.cdc.connector.configuration.condition.EventuateLocalCondition;
import com.kitaha.mica.event.cdc.connector.configuration.condition.EventuateTramCondition;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.BinlogEntryReaderProvider;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.DefaultSourceTableNameResolver;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.health.BinlogEntryReaderHealthCheck;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.health.CdcDataPublisherHealthCheck;
import com.kitaha.mica.event.cdc.local.common.CdcDataPublisher;
import com.kitaha.mica.event.cdc.local.common.EventuateConfigurationProperties;
import com.kitaha.mica.event.cdc.local.common.PublishingStrategy;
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

