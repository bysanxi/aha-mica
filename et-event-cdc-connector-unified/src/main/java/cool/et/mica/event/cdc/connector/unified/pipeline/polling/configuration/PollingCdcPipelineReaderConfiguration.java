package cool.et.mica.event.cdc.connector.unified.pipeline.polling.configuration;

import cool.et.mica.event.cdc.connector.unified.pipeline.common.configuration.CommonCdcDefaultPipelineReaderConfiguration;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.factory.CdcPipelineReaderFactory;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.properties.CdcPipelineReaderProperties;
import cool.et.mica.event.cdc.connector.unified.pipeline.polling.factory.PollingCdcPipelineReaderFactory;
import cool.et.mica.event.cdc.connector.unified.pipeline.polling.properties.PollingPipelineReaderProperties;
import cool.et.mica.event.cdc.local.common.ConnectionPoolConfigurationProperties;
import cool.et.mica.event.common.jdbc.OutboxPartitioningSpec;
import cool.et.mica.event.common.jdbc.sqldialect.SqlDialectSelector;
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
