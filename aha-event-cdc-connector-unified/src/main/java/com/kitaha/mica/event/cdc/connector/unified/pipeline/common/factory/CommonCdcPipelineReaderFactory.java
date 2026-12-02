package com.kitaha.mica.event.cdc.connector.unified.pipeline.common.factory;

import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.properties.CdcPipelineReaderProperties;
import com.kitaha.mica.event.cdc.local.common.BinlogEntryReader;
import com.kitaha.mica.event.cdc.local.common.ConnectionPoolConfigurationProperties;
import io.micrometer.core.instrument.MeterRegistry;

import javax.sql.DataSource;

abstract public class CommonCdcPipelineReaderFactory<PROPERTIES extends CdcPipelineReaderProperties, READER extends BinlogEntryReader>
        implements CdcPipelineReaderFactory<PROPERTIES, READER> {

  protected MeterRegistry meterRegistry;
  protected ConnectionPoolConfigurationProperties connectionPoolConfigurationProperties;


  public CommonCdcPipelineReaderFactory(MeterRegistry meterRegistry,
                                        ConnectionPoolConfigurationProperties connectionPoolConfigurationProperties) {
    this.meterRegistry = meterRegistry;
    this.connectionPoolConfigurationProperties = connectionPoolConfigurationProperties;
  }

  public abstract READER create(PROPERTIES cdcPipelineReaderProperties);

  protected DataSource createDataSource(PROPERTIES properties) {
    return DataSourceFactory.createDataSource(properties.getDataSourceUrl(),
            properties.getDataSourceDriverClassName(),
            properties.getDataSourceUserName(),
            properties.getDataSourcePassword(),
            connectionPoolConfigurationProperties);
  }
}
