package cool.et.mica.event.cdc.connector.unified.pipeline.dblog.mysqlbinlog.factory;

import cool.et.mica.event.cdc.local.mysql.binlog.DebeziumBinlogOffsetKafkaStore;

public interface DebeziumOffsetStoreFactory {
    DebeziumBinlogOffsetKafkaStore create();
}
