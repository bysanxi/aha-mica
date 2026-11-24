package cool.et.mica.event.cdc.connector.pipeline;

import cool.et.mica.event.cdc.connector.configuration.MessageTableChangesToDestinationsConfiguration;
import cool.et.mica.event.cdc.connector.unified.pipeline.CdcMessageCleanerConfigurator;
import cool.et.mica.event.cdc.connector.unified.pipeline.PipelineConfigPropertiesProvider;
import cool.et.mica.event.cdc.connector.unified.pipeline.UnifiedCdcConfigurator;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.configuration.CdcDataPublisherConfiguration;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.configuration.CdcDefaultPipelinePropertiesConfiguration;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.configuration.CdcPipelineFactoryConfiguration;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.factory.CdcPipelineReaderFactory;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.properties.RawUnifiedCdcProperties;
import cool.et.mica.event.cdc.connector.unified.pipeline.dblog.mysqlbinlog.configuration.MySqlBinlogCdcPipelineReaderConfiguration;
import cool.et.mica.event.cdc.connector.unified.pipeline.dblog.postgreswal.configuration.PostgresWalCdcPipelineReaderConfiguration;
import cool.et.mica.event.cdc.connector.unified.pipeline.polling.configuration.PollingCdcPipelineReaderConfiguration;
import cool.et.mica.event.cdc.local.common.ConnectionPoolConfigurationProperties;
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

