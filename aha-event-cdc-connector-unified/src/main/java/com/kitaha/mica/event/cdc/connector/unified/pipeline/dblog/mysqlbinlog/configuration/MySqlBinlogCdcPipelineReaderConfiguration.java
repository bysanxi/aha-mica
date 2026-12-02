package com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.mysqlbinlog.configuration;

import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.factory.CdcPipelineReaderFactory;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.properties.CdcPipelineReaderProperties;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.common.configuration.CommonDbLogCdcDefaultPipelineReaderConfiguration;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.common.factory.OffsetStoreFactory;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.mysqlbinlog.factory.DebeziumOffsetStoreFactory;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.mysqlbinlog.factory.MySqlBinlogCdcPipelineReaderFactory;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.mysqlbinlog.properties.MySqlBinlogCdcPipelineReaderProperties;
import com.kitaha.mica.event.cdc.local.common.ConnectionPoolConfigurationProperties;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MySqlBinlogCdcPipelineReaderConfiguration extends CommonDbLogCdcDefaultPipelineReaderConfiguration {

    @Bean("eventuateLocalMySqlBinlogCdcPipelineReaderFactory")
    public CdcPipelineReaderFactory mySqlBinlogCdcPipelineReaderFactory(MeterRegistry meterRegistry,
                                                                        OffsetStoreFactory offsetStoreFactory,
                                                                        DebeziumOffsetStoreFactory debeziumOffsetStoreFactory,
                                                                        ConnectionPoolConfigurationProperties connectionPoolConfigurationProperties) {

        return new MySqlBinlogCdcPipelineReaderFactory(meterRegistry,
                offsetStoreFactory,
                debeziumOffsetStoreFactory,
                connectionPoolConfigurationProperties);
    }

    @Conditional(MySqlBinlogCondition.class)
    @Bean("defaultCdcPipelineReaderFactory")
    public CdcPipelineReaderFactory defaultMySqlBinlogCdcPipelineFactory(MeterRegistry meterRegistry,
                                                                         OffsetStoreFactory offsetStoreFactory,
                                                                         DebeziumOffsetStoreFactory debeziumOffsetStoreFactory,
                                                                         ConnectionPoolConfigurationProperties connectionPoolConfigurationProperties) {

        return new MySqlBinlogCdcPipelineReaderFactory(meterRegistry,
                offsetStoreFactory,
                debeziumOffsetStoreFactory,
                connectionPoolConfigurationProperties);
    }

    @Conditional(MySqlBinlogCondition.class)
    @Bean
    public CdcPipelineReaderProperties defaultMySqlPipelineReaderProperties() {
        MySqlBinlogCdcPipelineReaderProperties mySqlBinlogCdcPipelineReaderProperties = createMySqlBinlogCdcPipelineReaderProperties();

        mySqlBinlogCdcPipelineReaderProperties.setType(MySqlBinlogCdcPipelineReaderFactory.TYPE);

        initCommonDbLogCdcPipelineReaderProperties(mySqlBinlogCdcPipelineReaderProperties);
        initCdcPipelineReaderProperties(mySqlBinlogCdcPipelineReaderProperties);

        mySqlBinlogCdcPipelineReaderProperties.setMySqlBinlogClientUniqueId(eventuateConfigurationProperties.getMySqlBinlogClientUniqueId());

        return mySqlBinlogCdcPipelineReaderProperties;
    }

    private MySqlBinlogCdcPipelineReaderProperties createMySqlBinlogCdcPipelineReaderProperties() {
        MySqlBinlogCdcPipelineReaderProperties mySqlBinlogCdcPipelineReaderProperties = new MySqlBinlogCdcPipelineReaderProperties();

        mySqlBinlogCdcPipelineReaderProperties.setCdcDbUserName(eventuateConfigurationProperties.getDbUserName());
        mySqlBinlogCdcPipelineReaderProperties.setCdcDbPassword(eventuateConfigurationProperties.getDbPassword());
        mySqlBinlogCdcPipelineReaderProperties.setReadOldDebeziumDbOffsetStorageTopic(eventuateConfigurationProperties.getReadOldDebeziumDbOffsetStorageTopic());
        mySqlBinlogCdcPipelineReaderProperties.setOffsetStoreKey(eventuateConfigurationProperties.getOffsetStoreKey());

        return mySqlBinlogCdcPipelineReaderProperties;
    }
}
