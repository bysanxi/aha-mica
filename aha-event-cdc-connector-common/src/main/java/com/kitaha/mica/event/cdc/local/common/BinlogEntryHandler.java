package com.kitaha.mica.event.cdc.local.common;

import com.kitaha.mica.event.common.jdbc.EventuateSchema;
import com.kitaha.mica.event.common.jdbc.SchemaAndTable;
import com.kitaha.mica.event.common.jdbc.sqldialect.EventuateSqlDialect;
import com.kitaha.mica.event.local.BinLogEvent;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public class BinlogEntryHandler<EVENT extends BinLogEvent> {
    protected SchemaAndTable schemaAndTable;
    protected BinlogEntryToEventConverter<EVENT> binlogEntryToEventConverter;
    protected Function<EVENT, CompletableFuture<?>> eventPublisher;

    public BinlogEntryHandler(SchemaAndTable schemaAndTable,
                              BinlogEntryToEventConverter<EVENT> binlogEntryToEventConverter,
                              Function<EVENT, CompletableFuture<?>> eventPublisher) {

        this.schemaAndTable = schemaAndTable;
        this.binlogEntryToEventConverter = binlogEntryToEventConverter;
        this.eventPublisher = eventPublisher;
    }

    public String getQualifiedTable() {
        return new EventuateSchema(schemaAndTable.getSchema()).qualifyTable(schemaAndTable.getTableName());
    }

    public String getQualifiedTable(EventuateSqlDialect dialect) {
        return new EventuateSchema(schemaAndTable.getSchema())
                .qualifyTable(schemaAndTable.getTableName(), dialect::getIdentifierQuoteString);
    }

    public SchemaAndTable getSchemaAndTable() {
        return schemaAndTable;
    }

    public boolean isFor(SchemaAndTable schemaAndTable) {
        return this.schemaAndTable.equals(schemaAndTable);
    }

    public CompletableFuture<?> publish(BinlogEntry binlogEntry, Integer partitionOffset) {
        return binlogEntryToEventConverter
                .convert(binlogEntry, partitionOffset)
                .map(eventPublisher::apply)
                .orElse(CompletableFuture.completedFuture(null));
    }

    public String getDestinationColumn() {
        return binlogEntryToEventConverter.getDestinationColumn();
    }
}

