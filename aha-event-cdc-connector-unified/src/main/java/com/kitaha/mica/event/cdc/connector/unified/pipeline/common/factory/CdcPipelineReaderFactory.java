package com.kitaha.mica.event.cdc.connector.unified.pipeline.common.factory;

import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.properties.CdcPipelineReaderProperties;
import com.kitaha.mica.event.cdc.local.common.BinlogEntryReader;

public interface CdcPipelineReaderFactory<PROPERTIES extends CdcPipelineReaderProperties, READER extends BinlogEntryReader> {
    boolean supports(String type);
    Class<PROPERTIES> propertyClass();
    READER create(PROPERTIES cdcPipelineReaderProperties);
}
