# CDC configuration reference

English | [简体中文](cdc-reference.zh-CN.md)

Use this reference alongside the [CDC deployment guide](cdc.md). The executable JAR defaults to MySQL polling, Redis Streams, and a single pipeline on the `message` table. Spring Boot can load overrides from an external properties file. [Packaged defaults](../../aha-event-cdc-service/src/main/resources/application.properties)

## Default reader and pipeline

- `spring.profiles.active` selects the broker and reader mode. Use `EventuatePolling` for JDBC polling or `PostgresWal` for PostgreSQL WAL. MySQL binlog is selected for the default reader when neither reader profile is active.
- `spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password`, and `spring.datasource.driver.class.name` supply the default reader's data source. Use the dotted driver property spelling shown here for CDC. Spring Boot applications that embed the Aha Mica JDBC publisher or consumer use `spring.datasource.driver-class-name`.
- `eventuatelocal.cdc.reader.name` names the reader. `eventuatelocal.cdc.leadership.lock.path` identifies the election lock. The JAR sets the reader name to `mysqlreader`; the configuration class defaults the lock path to `/eventuatelocal/cdc/leader`.
- `eventuate.database.schema` selects the source schema. `eventuatelocal.cdc.source.table.name` overrides the source table. `eventuate.cdc.type=EventuateTram` selects the `message` pipeline. This configuration value is part of Aha Mica's current configuration interface.
- `eventuate.outbox.id` supplies the CDC reader ID used to form message IDs from database-generated values. The JAR configures `1`. Using the repository's string-ID MySQL schema, keep the publishing application on application-generated IDs. [Message ID strategies](../design/transactional-messaging.md#jdbc-publishing-and-message-ids)

## Named readers

Declare a named reader under `eventuate.cdc.reader.<name>.<field>`. Provide `type`, `dataSourceUrl`, `dataSourceUserName`, `dataSourcePassword`, `dataSourceDriverClassName`, `leadershipLockPath`, and `outboxId`. The map key supplies the reader name. Use an explicit lock path for each independently active reader.

### Polling

Set `type=polling`. The following list shows each named-reader field and the corresponding default-reader setting.

- `pollingIntervalInMilliseconds` defaults to `500`. Default reader key is `eventuatelocal.cdc.polling.interval.in.milliseconds`. This is the delay after a poll that finds no rows.
- `maxEventsPerPolling` defaults to `1000`. Default reader key is `eventuatelocal.cdc.max.events.per.polling`. It limits records in a query.
- `maxAttemptsForPolling` defaults to `100`. Default reader key is `eventuatelocal.cdc.max.attempts.for.polling`.
- `pollingRetryIntervalInMilliseconds` defaults to `500`. The existing default-reader key is spelled `eventuatelocal.cdc.polling.retry.interval.in.milleseconds`.

### MySQL binlog

Set `type=mysql-binlog` and provide `cdcDbUserName`, `cdcDbPassword`, `mySqlBinlogClientUniqueId`, and `readOldDebeziumDbOffsetStorageTopic`. For a new reader, use `false` for the last setting. The default reader reads the corresponding settings from `eventuatelocal.cdc.db.user.name`, `eventuatelocal.cdc.db.password`, `eventuatelocal.cdc.mysql.binlog.client.unique.id`, and `eventuatelocal.cdc.read.old.debezium.db.offset.storage.topic`.

Use `offsetStoreKey` to set the offset record key. It falls back to the reader name. The default-reader override is `eventuatelocal.cdc.offset.store.key`. The standalone CDC wiring uses the JDBC `offset_store` table. The current MySQL reader creates this store in `aha_mica`, while `monitoringSchema` selects the schema for reader monitoring. The source-table schema is controlled by the pipeline. Prepare these schemas before starting a log reader. [MySQL reader factory](../../aha-event-cdc-connector-unified/src/main/java/com/kitaha/mica/event/cdc/connector/unified/pipeline/dblog/mysqlbinlog/factory/MySqlBinlogCdcPipelineReaderFactory.java) · [JDBC offset store](../../aha-event-cdc-connector/src/main/java/com/kitaha/mica/event/cdc/connector/JdbcOffsetStore.java)

### PostgreSQL WAL

Set `type=postgres-wal`. Named readers can set `postgresReplicationSlotName` (default `eventuate_slot`), `additionalServiceReplicationSlotName` (default `eventuate_offset_control_slot`), and `waitForOffsetSyncTimeoutInMilliseconds` (default `60000`). Provision the required logical replication permissions and monitor the slot's progress and retained WAL. [PostgreSQL reader properties](../../aha-event-cdc-connector-unified/src/main/java/com/kitaha/mica/event/cdc/connector/unified/pipeline/dblog/postgreswal/properties/PostgresWalCdcPipelineReaderProperties.java)

## Named pipelines

Declare a pipeline under `eventuate.cdc.pipeline.<name>.<field>`. For a transactional outbox, set `type=eventuate-tram` and `reader` to the declared reader name. Set `eventuateDatabaseSchema` and `sourceTableName` to identify the table explicitly. A named reader can serve multiple pipelines that use the same database instance. Configure the reader and pipeline together so the pipeline resolves the intended reader. [Example with two outboxes](cdc.md#read-multiple-outboxes-with-one-reader)

## Verification and operations

Confirm the selected broker profile, source schema, election backend, and reader name in each environment. Keep the reader's lock path and offset identity stable across replicas of that reader. Use distinct locks and appropriate offset keys or slots for independent readers. [CDC operations](cdc-operations.md)
