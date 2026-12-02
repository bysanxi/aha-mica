package com.kitaha.mica.event.cdc.connector.unified.pipeline.common.factory;

import com.kitaha.mica.event.cdc.local.common.BinlogEntryToEventConverter;
import com.kitaha.mica.event.local.BinLogEvent;

import java.util.function.Function;

public interface BinlogEntryToEventConverterFactory<EVENT extends BinLogEvent> extends Function<Long, BinlogEntryToEventConverter<EVENT>> {
}
