package cool.et.mica.event.cdc.connector.unified.pipeline.common.factory;

import cool.et.mica.event.cdc.connector.unified.pipeline.common.BinlogEntryReaderProvider;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.CdcPipeline;
import cool.et.mica.event.cdc.connector.unified.pipeline.common.properties.CdcPipelineProperties;
import cool.et.mica.event.cdc.local.common.BinlogEntryReader;
import cool.et.mica.event.cdc.local.common.CdcDataPublisher;
import cool.et.mica.event.common.jdbc.EventuateSchema;
import cool.et.mica.event.local.BinLogEvent;

public class CdcPipelineFactory<EVENT extends BinLogEvent> {

    private String type;
    private BinlogEntryReaderProvider binlogEntryReaderProvider;
    private CdcDataPublisher<EVENT> cdcDataPublisher;
    private BinlogEntryToEventConverterFactory<EVENT> binlogEntryToEventConverterFactory;

    public CdcPipelineFactory(String type,
                              BinlogEntryReaderProvider binlogEntryReaderProvider,
                              CdcDataPublisher<EVENT> cdcDataPublisher,
                              BinlogEntryToEventConverterFactory<EVENT> binlogEntryToEventConverterFactory) {
        this.type = type;
        this.binlogEntryReaderProvider = binlogEntryReaderProvider;
        this.cdcDataPublisher = cdcDataPublisher;
        this.binlogEntryToEventConverterFactory = binlogEntryToEventConverterFactory;
    }

    public boolean supports(String type) {
        return this.type.equals(type);
    }

    public CdcPipeline<EVENT> create(CdcPipelineProperties cdcPipelineProperties) {
        BinlogEntryReader binlogEntryReader = binlogEntryReaderProvider
                .getRequired(cdcPipelineProperties.getReader())
                .getBinlogEntryReader();

        EventuateSchema eventuateSchema = new EventuateSchema(cdcPipelineProperties.getEventuateDatabaseSchema());

        binlogEntryReader.addBinlogEntryHandler(eventuateSchema,
                cdcPipelineProperties.getSourceTableName(),
                binlogEntryToEventConverterFactory.apply(binlogEntryReader.getOutboxId()),
                cdcDataPublisher::sendMessage);

        return new CdcPipeline<>(cdcDataPublisher);
    }
}

