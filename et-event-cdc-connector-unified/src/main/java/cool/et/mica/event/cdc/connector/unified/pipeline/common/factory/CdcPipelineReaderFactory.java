package cool.et.mica.event.cdc.connector.unified.pipeline.common.factory;

import cool.et.mica.event.cdc.connector.unified.pipeline.common.properties.CdcPipelineReaderProperties;
import cool.et.mica.event.cdc.local.common.BinlogEntryReader;

public interface CdcPipelineReaderFactory<PROPERTIES extends CdcPipelineReaderProperties, READER extends BinlogEntryReader> {
    boolean supports(String type);
    Class<PROPERTIES> propertyClass();
    READER create(PROPERTIES cdcPipelineReaderProperties);
}
