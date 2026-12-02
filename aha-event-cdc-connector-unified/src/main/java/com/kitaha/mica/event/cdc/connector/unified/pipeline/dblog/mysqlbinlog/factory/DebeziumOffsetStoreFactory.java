package com.kitaha.mica.event.cdc.connector.unified.pipeline.dblog.mysqlbinlog.factory;

import com.kitaha.mica.event.cdc.local.mysql.binlog.DebeziumBinlogOffsetKafkaStore;

public interface DebeziumOffsetStoreFactory {
    DebeziumBinlogOffsetKafkaStore create();
}
