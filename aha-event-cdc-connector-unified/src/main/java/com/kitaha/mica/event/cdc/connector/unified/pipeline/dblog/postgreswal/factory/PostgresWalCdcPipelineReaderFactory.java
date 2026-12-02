package com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.postgreswal.factory;

import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.factory.CommonCdcPipelineReaderFactory;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.postgreswal.properties.PostgresWalCdcPipelineReaderProperties;
import com.kitaha.mica.event.cdc.local.common.ConnectionPoolConfigurationProperties;
import com.kitaha.mica.event.cdc.local.postgres.wal.PostgresWalClient;
import com.kitaha.mica.event.common.jdbc.EventuateSchema;
import io.micrometer.core.instrument.MeterRegistry;

import javax.sql.DataSource;

public class PostgresWalCdcPipelineReaderFactory
        extends CommonCdcPipelineReaderFactory<PostgresWalCdcPipelineReaderProperties, PostgresWalClient> {

  public static final String TYPE = "postgres-wal";

  public PostgresWalCdcPipelineReaderFactory(MeterRegistry meterRegistry,
                                             ConnectionPoolConfigurationProperties connectionPoolConfigurationProperties) {

    super(meterRegistry,
            connectionPoolConfigurationProperties);
  }

  @Override
  public boolean supports(String type) {
    return TYPE.equals(type);
  }

  @Override
  public Class<PostgresWalCdcPipelineReaderProperties> propertyClass() {
    return PostgresWalCdcPipelineReaderProperties.class;
  }

  @Override
  public PostgresWalClient create(PostgresWalCdcPipelineReaderProperties readerProperties) {

    DataSource dataSource = createDataSource(readerProperties);

    return new PostgresWalClient(meterRegistry,
            readerProperties.getDataSourceUrl(),
            readerProperties.getDataSourceUserName(),
            readerProperties.getDataSourcePassword(),
            readerProperties.getPostgresWalIntervalInMilliseconds(),
            readerProperties.getBinlogConnectionTimeoutInMilliseconds(),
            readerProperties.getMaxAttemptsForBinlogConnection(),
            readerProperties.getPostgresReplicationStatusIntervalInMilliseconds(),
            readerProperties.getPostgresReplicationSlotName(),
            dataSource,
            readerProperties.getReaderName(),
            readerProperties.getReplicationLagMeasuringIntervalInMilliseconds(),
            readerProperties.getMonitoringRetryIntervalInMilliseconds(),
            readerProperties.getMonitoringRetryAttempts(),
            readerProperties.getAdditionalServiceReplicationSlotName(),
            readerProperties.getWaitForOffsetSyncTimeoutInMilliseconds(),
            new EventuateSchema(readerProperties.getMonitoringSchema()),
            readerProperties.getOutboxId());
  }
}
