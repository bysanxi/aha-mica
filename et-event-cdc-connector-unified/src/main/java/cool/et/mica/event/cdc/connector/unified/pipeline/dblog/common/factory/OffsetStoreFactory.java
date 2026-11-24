package cool.et.mica.event.cdc.connector.unified.pipeline.dblog.common.factory;

import cool.et.mica.event.cdc.connector.unified.pipeline.dblog.common.properties.CommonDbLogCdcPipelineReaderProperties;
import cool.et.mica.event.cdc.local.db.log.common.OffsetStore;
import cool.et.mica.event.common.jdbc.EventuateSchema;

import javax.sql.DataSource;

public interface OffsetStoreFactory {
    OffsetStore create(CommonDbLogCdcPipelineReaderProperties properties,
                       DataSource dataSource,
                       EventuateSchema eventuateSchema,
                       String clientName);
}
