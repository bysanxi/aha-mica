package com.kitaha.mica.event.cdc.connector.unified.pipeline.polling.configuration;

import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.configuration.CommonCdcDefaultPipelineReaderConfiguration;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.factory.CdcPipelineReaderFactory;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.properties.CdcPipelineReaderProperties;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.polling.factory.PollingCdcPipelineReaderFactory;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.polling.properties.PollingPipelineReaderProperties;
import com.kitaha.mica.event.cdc.local.common.ConnectionPoolConfigurationProperties;
import com.kitaha.mica.event.common.jdbc.OutboxPartitioningSpec;
import com.kitaha.mica.event.common.jdbc.sqldialect.SqlDialectSelector;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.Arrays;
import java.util.HashSet;

@Configuration
public class PollingCdcPipelineReaderConfiguration extends CommonCdcDefaultPipelineReaderConfiguration {

  @Bean("eventuateLocalPollingCdcPipelineReaderFactory")
  public CdcPipelineReaderFactory pollingCdcPipelineReaderFactory(MeterRegistry meterRegistry,
                                                                  SqlDialectSelector sqlDialectSelector,
                                                                  ConnectionPoolConfigurationProperties connectionPoolConfigurationProperties) {

    return new PollingCdcPipelineReaderFactory(meterRegistry,
            sqlDialectSelector,
            connectionPoolConfigurationProperties);
  }

  @Profile("EventuatePolling")
  @Bean("defaultCdcPipelineReaderFactory")
  public CdcPipelineReaderFactory defaultPollingCdcPipelineReaderFactory(MeterRegistry meterRegistry,
                                                                         SqlDialectSelector sqlDialectSelector,
                                                                         ConnectionPoolConfigurationProperties connectionPoolConfigurationProperties) {

    return new PollingCdcPipelineReaderFactory(meterRegistry,
            sqlDialectSelector,
            connectionPoolConfigurationProperties);
  }

  @Profile("EventuatePolling")
  @Bean
  public CdcPipelineReaderProperties defaultPollingPipelineReaderProperties() {
    PollingPipelineReaderProperties pollingPipelineReaderProperties = createPollingPipelineReaderProperties();

    pollingPipelineReaderProperties.setType(PollingCdcPipelineReaderFactory.TYPE);

    initCdcPipelineReaderProperties(pollingPipelineReaderProperties);

    return pollingPipelineReaderProperties;
  }

  private PollingPipelineReaderProperties createPollingPipelineReaderProperties() {
    PollingPipelineReaderProperties pollingPipelineReaderProperties = new PollingPipelineReaderProperties();

    pollingPipelineReaderProperties.setPollingIntervalInMilliseconds(eventuateConfigurationProperties.getPollingIntervalInMilliseconds());
    pollingPipelineReaderProperties.setMaxEventsPerPolling(eventuateConfigurationProperties.getMaxEventsPerPolling());
    pollingPipelineReaderProperties.setMaxAttemptsForPolling(eventuateConfigurationProperties.getMaxAttemptsForPolling());
    pollingPipelineReaderProperties.setPollingRetryIntervalInMilliseconds(eventuateConfigurationProperties.getPollingRetryIntervalInMilliseconds());
    pollingPipelineReaderProperties.setPollingParallelChannels(new HashSet<>(Arrays.asList(eventuateConfigurationProperties.getPollingParallelChannels())));

    pollingPipelineReaderProperties.setOutboxPartitioning(new OutboxPartitioningSpec(eventuateConfigurationProperties.getOutboxTables(), eventuateConfigurationProperties.getOutboxTablePartitions()));

    return pollingPipelineReaderProperties;
  }
}
