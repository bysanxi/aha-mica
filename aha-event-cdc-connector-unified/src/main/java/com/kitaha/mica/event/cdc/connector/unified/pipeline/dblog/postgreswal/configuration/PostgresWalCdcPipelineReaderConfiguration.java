package com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.postgreswal.configuration;

import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.factory.CdcPipelineReaderFactory;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.properties.CdcPipelineReaderProperties;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.common.configuration.CommonDbLogCdcDefaultPipelineReaderConfiguration;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.postgreswal.factory.PostgresWalCdcPipelineReaderFactory;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.postgreswal.properties.PostgresWalCdcPipelineReaderProperties;
import com.kitaha.mica.event.cdc.local.common.ConnectionPoolConfigurationProperties;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class PostgresWalCdcPipelineReaderConfiguration extends CommonDbLogCdcDefaultPipelineReaderConfiguration {

  @Bean("eventuateLocalPostgresWalCdcPipelineReaderFactory")
  public CdcPipelineReaderFactory postgresWalCdcPipelineReaderFactory(MeterRegistry meterRegistry,
                                                                      ConnectionPoolConfigurationProperties connectionPoolConfigurationProperties) {

    return new PostgresWalCdcPipelineReaderFactory(meterRegistry,
            connectionPoolConfigurationProperties);
  }

  @Profile("PostgresWal")
  @Bean("defaultCdcPipelineReaderFactory")
  public CdcPipelineReaderFactory defaultPostgresWalCdcPipelineReaderFactory(MeterRegistry meterRegistry,
                                                                             ConnectionPoolConfigurationProperties connectionPoolConfigurationProperties) {

    return new PostgresWalCdcPipelineReaderFactory(meterRegistry,
            connectionPoolConfigurationProperties);
  }

  @Profile("PostgresWal")
  @Bean
  public CdcPipelineReaderProperties defaultPostgresWalPipelineReaderProperties() {
    PostgresWalCdcPipelineReaderProperties postgresWalCdcPipelineReaderProperties = createPostgresWalCdcPipelineReaderProperties();

    postgresWalCdcPipelineReaderProperties.setType(PostgresWalCdcPipelineReaderFactory.TYPE);


    initCommonDbLogCdcPipelineReaderProperties(postgresWalCdcPipelineReaderProperties);
    initCdcPipelineReaderProperties(postgresWalCdcPipelineReaderProperties);

    return postgresWalCdcPipelineReaderProperties;
  }

  private PostgresWalCdcPipelineReaderProperties createPostgresWalCdcPipelineReaderProperties() {
    PostgresWalCdcPipelineReaderProperties postgresWalCdcPipelineReaderProperties = new PostgresWalCdcPipelineReaderProperties();

    postgresWalCdcPipelineReaderProperties.setPostgresReplicationStatusIntervalInMilliseconds(eventuateConfigurationProperties.getPostgresReplicationStatusIntervalInMilliseconds());
    postgresWalCdcPipelineReaderProperties.setPostgresReplicationSlotName(eventuateConfigurationProperties.getPostgresReplicationSlotName());
    postgresWalCdcPipelineReaderProperties.setPostgresWalIntervalInMilliseconds(eventuateConfigurationProperties.getPostgresWalIntervalInMilliseconds());

    return postgresWalCdcPipelineReaderProperties;
  }
}
