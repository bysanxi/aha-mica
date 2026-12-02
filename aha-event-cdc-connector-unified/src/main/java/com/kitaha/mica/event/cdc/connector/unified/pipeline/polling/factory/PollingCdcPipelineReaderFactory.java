package com.kitaha.mica.event.cdc.connector.unified.pipeline.polling.factory;

import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.factory.CommonCdcPipelineReaderFactory;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.polling.properties.PollingPipelineReaderProperties;
import com.kitaha.mica.event.cdc.local.common.ConnectionPoolConfigurationProperties;
import com.kitaha.mica.event.cdc.local.polling.ParallelPollingChannels;
import com.kitaha.mica.event.cdc.local.polling.PollingDao;
import com.kitaha.mica.event.common.jdbc.sqldialect.SqlDialectSelector;
import io.micrometer.core.instrument.MeterRegistry;

public class PollingCdcPipelineReaderFactory extends CommonCdcPipelineReaderFactory<PollingPipelineReaderProperties, PollingDao> {

  public static final String TYPE = "polling";

  private SqlDialectSelector sqlDialectSelector;

  public PollingCdcPipelineReaderFactory(MeterRegistry meterRegistry,
                                         SqlDialectSelector sqlDialectSelector,
                                         ConnectionPoolConfigurationProperties connectionPoolConfigurationProperties) {

    super(meterRegistry, connectionPoolConfigurationProperties);

    this.sqlDialectSelector = sqlDialectSelector;
  }

  @Override
  public boolean supports(String type) {
    return TYPE.equals(type);
  }

  @Override
  public PollingDao create(PollingPipelineReaderProperties readerProperties) {

    return new PollingDao(meterRegistry,
            readerProperties.getDataSourceUrl(),
            createDataSource(readerProperties),
            readerProperties.getMaxEventsPerPolling(),
            readerProperties.getMaxAttemptsForPolling(),
            readerProperties.getPollingRetryIntervalInMilliseconds(),
            readerProperties.getPollingIntervalInMilliseconds(),
            readerProperties.getReaderName(),
            sqlDialectSelector.getDialect(readerProperties.getDataSourceDriverClassName()),
            readerProperties.getOutboxId(),
            new ParallelPollingChannels(readerProperties.getPollingParallelChannels()),
            readerProperties.getOutboxPartitioning());
  }

  @Override
  public Class<PollingPipelineReaderProperties> propertyClass() {
    return PollingPipelineReaderProperties.class;
  }
}
