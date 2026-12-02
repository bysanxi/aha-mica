package com.kitaha.mica.event.cdc.local.mysql.binlog;

import com.github.shyiko.mysql.binlog.event.deserialization.UpdateRowsEventDataDeserializer;
import com.github.shyiko.mysql.binlog.io.ByteArrayInputStream;
import com.kitaha.mica.event.cdc.local.db.log.common.DbLogMetrics;

import java.io.IOException;
import java.io.Serializable;
import java.util.BitSet;

public class UpdateRowsDeserializer extends UpdateRowsEventDataDeserializer {

    private DbLogMetrics dbLogMetrics;

    public UpdateRowsDeserializer(TableMapper tableMapper, DbLogMetrics dbLogMetrics) {
        super(tableMapper.getMappings());
        this.dbLogMetrics = dbLogMetrics;
    }

    @Override
    protected Serializable[] deserializeRow(long tableId, BitSet includedColumns, ByteArrayInputStream inputStream) throws IOException {
        dbLogMetrics.onBinlogEntryProcessed();
        return super.deserializeRow(tableId, includedColumns, inputStream);
    }
}

