package com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.common.factory;

import com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.common.properties.CommonDbLogCdcPipelineReaderProperties;
import com.kitaha.mica.event.cdc.local.db.log.common.OffsetStore;
import com.kitaha.mica.event.common.jdbc.EventuateSchema;

import javax.sql.DataSource;

public interface OffsetStoreFactory {
    OffsetStore create(CommonDbLogCdcPipelineReaderProperties properties,
                       DataSource dataSource,
                       EventuateSchema eventuateSchema,
                       String clientName);
}
