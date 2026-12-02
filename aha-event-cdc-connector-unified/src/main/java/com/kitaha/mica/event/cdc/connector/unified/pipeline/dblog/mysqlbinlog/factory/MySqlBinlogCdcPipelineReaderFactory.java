package com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.mysqlbinlog.factory;

import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.factory.CommonCdcPipelineReaderFactory;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.common.factory.OffsetStoreFactory;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.mysqlbinlog.properties.MySqlBinlogCdcPipelineReaderProperties;
import com.kitaha.mica.event.cdc.local.common.ConnectionPoolConfigurationProperties;
import com.kitaha.mica.event.cdc.local.db.log.common.OffsetStore;
import com.kitaha.mica.event.cdc.local.mysql.binlog.DebeziumBinlogOffsetKafkaStore;
import com.kitaha.mica.event.cdc.local.mysql.binlog.MySqlBinaryLogClient;
import com.kitaha.mica.event.common.jdbc.EventuateSchema;
import io.micrometer.core.instrument.MeterRegistry;

import javax.sql.DataSource;
import java.util.Optional;

public class MySqlBinlogCdcPipelineReaderFactory extends CommonCdcPipelineReaderFactory<MySqlBinlogCdcPipelineReaderProperties, MySqlBinaryLogClient> {
  public static final String TYPE = "mysql-binlog";

  private DebeziumOffsetStoreFactory debeziumOffsetStoreFactory;
  private OffsetStoreFactory offsetStoreFactory;

  public MySqlBinlogCdcPipelineReaderFactory(MeterRegistry meterRegistry,
                                             OffsetStoreFactory offsetStoreFactory,
                                             DebeziumOffsetStoreFactory debeziumOffsetStoreFactory,
                                             ConnectionPoolConfigurationProperties connectionPoolConfigurationProperties) {

    super(meterRegistry,
            connectionPoolConfigurationProperties);

    this.debeziumOffsetStoreFactory = debeziumOffsetStoreFactory;
    this.offsetStoreFactory = offsetStoreFactory;
  }

  @Override
  public boolean supports(String type) {
    return TYPE.equals(type);
  }

  @Override
  public Class<MySqlBinlogCdcPipelineReaderProperties> propertyClass() {
    return MySqlBinlogCdcPipelineReaderProperties.class;
  }

  @Override
  public MySqlBinaryLogClient create(MySqlBinlogCdcPipelineReaderProperties readerProperties) {
    DataSource dataSource = createDataSource(readerProperties);

    Optional<DebeziumBinlogOffsetKafkaStore> debeziumBinlogOffsetKafkaStore =
            readerProperties.getReadOldDebeziumDbOffsetStorageTopic()
                    ? Optional.of(debeziumOffsetStoreFactory.create())
                    : Optional.empty();

    OffsetStore offsetStore = offsetStoreFactory.create(readerProperties,
            dataSource,
            new EventuateSchema(EventuateSchema.DEFAULT_SCHEMA),
            readerProperties.getOffsetStoreKey());

    return new MySqlBinaryLogClient(meterRegistry,
            readerProperties.getCdcDbUserName(),
            readerProperties.getCdcDbPassword(),
            readerProperties.getDataSourceUrl(),
            createDataSource(readerProperties),
            readerProperties.getReaderName(),
            readerProperties.getMySqlBinlogClientUniqueId(),
            readerProperties.getBinlogConnectionTimeoutInMilliseconds(),
            readerProperties.getMaxAttemptsForBinlogConnection(),
            offsetStore,
            debeziumBinlogOffsetKafkaStore,
            readerProperties.getReplicationLagMeasuringIntervalInMilliseconds(),
            readerProperties.getMonitoringRetryIntervalInMilliseconds(),
            readerProperties.getMonitoringRetryAttempts(),
            new EventuateSchema(readerProperties.getMonitoringSchema()),
            readerProperties.getOutboxId());
  }
}
