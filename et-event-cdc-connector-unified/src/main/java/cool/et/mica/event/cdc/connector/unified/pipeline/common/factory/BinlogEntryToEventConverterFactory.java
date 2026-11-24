package cool.et.mica.event.cdc.connector.unified.pipeline.common.factory;

import cool.et.mica.event.cdc.local.common.BinlogEntryToEventConverter;
import cool.et.mica.event.local.BinLogEvent;

import java.util.function.Function;

public interface BinlogEntryToEventConverterFactory<EVENT extends BinLogEvent> extends Function<Long, BinlogEntryToEventConverter<EVENT>> {
}
