package com.kitaha.mica.event.cdc.connector.pipeline;

import com.kitaha.mica.event.cdc.connector.configuration.MessageTableChangesToDestinationsConfiguration;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.CdcMessageCleanerConfigurator;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.PipelineConfigPropertiesProvider;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.UnifiedCdcConfigurator;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.configuration.CdcDefaultPipelinePropertiesConfiguration;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.configuration.CdcPipelineFactoryConfiguration;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.factory.CdcPipelineReaderFactory;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.properties.RawUnifiedCdcProperties;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.mysqlbinlog.configuration.MySqlBinlogCdcPipelineReaderConfiguration;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.postgreswal.configuration.PostgresWalCdcPipelineReaderConfiguration;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.polling.configuration.PollingCdcPipelineReaderConfiguration;
import com.kitaha.mica.event.cdc.local.common.ConnectionPoolConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import java.util.Collection;

@Configuration
@Import({MessageTableChangesToDestinationsConfiguration.class,

        CdcDataPublisherConfiguration.class,

        CdcDefaultPipelinePropertiesConfiguration.class,
        CdcPipelineFactoryConfiguration.class,
        DefaultEventuateLocalCdcPipelineFactoryConfiguration.class,
        DefaultTramCdcPipelineFactoryConfiguration.class,
        CdcTramPipelineFactoryConfiguration.class,

        MySqlBinlogCdcPipelineReaderConfiguration.class,
        PollingCdcPipelineReaderConfiguration.class,
        PostgresWalCdcPipelineReaderConfiguration.class})
@EnableConfigurationProperties({RawUnifiedCdcProperties.class, ConnectionPoolConfigurationProperties.class})
public class CdcTramPipelineConfiguration {
    @Bean
    public UnifiedCdcConfigurator unifiedCdcConfigurator() {
        return new UnifiedCdcConfigurator();
    }

    @Bean
    public PipelineConfigPropertiesProvider pipelineConfigPropertiesProvider(RawUnifiedCdcProperties rawUnifiedCdcProperties, Collection<CdcPipelineReaderFactory> cdcPipelineReaderFactories) {
        return new PipelineConfigPropertiesProvider(rawUnifiedCdcProperties, cdcPipelineReaderFactories);
    }

    @Bean
    public CdcMessageCleanerConfigurator cdcMessageCleanerConfigurator() {
        return new CdcMessageCleanerConfigurator();
    }
}

