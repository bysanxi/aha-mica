# CDC operations

English | [简体中文](cdc-operations.zh-CN.md)

This guide assumes the CDC service is configured and running. [Deployment guide](cdc.md) · [Configuration reference](cdc-reference.md)

## Roll out and verify delivery

1. Verify each reader's JDBC connection, schema, and broker access. For replicated CDC instances, verify access to the same election backend and confirm that replicas of one logical reader use the same lock path.
2. Check `GET /actuator/health` and review CDC logs. The reader health indicator reports processing errors and connection problems, and can identify a reader that is waiting for leadership. An idle replica can be expected while another replica holds the lock.
3. Publish an application event with a known ID or aggregate ID. Verify the outbox row, delivery to the destination, and the subscriber's business result. A healthy process and a successful broker send only cover part of that path.

To verify the full path in an isolated environment, follow the [local order walkthrough](local-smoke-test.md).

## Diagnose where delivery stopped

- **The outbox row is missing.** Check whether the business transaction committed, whether the publisher was called, and which schema and data source it uses.
- **The outbox row remains pending in polling mode.** Check the active reader, its database permissions, broker connectivity, and schema and table settings. Group pending rows by destination to distinguish a widespread backlog from a single affected destination.
- **The broker has the message but the handler did not run.** Check channel mapping, broker bindings or partitions, subscription ID, and event type. If JDBC deduplication is enabled, check `received_messages` for the subscriber ID and message ID.
- **The handler ran more than once.** Check whether the same subscription ID is used across replicas, whether the detector is SQL-backed or custom, and whether a retention job removed deduplication records. Side effects outside the database transaction need application-level idempotency.

```sql
SELECT destination, COUNT(*) AS pending_messages
FROM message
WHERE published = 0
GROUP BY destination;
```

For polling, `GET /actuator/prometheus` exposes metrics backed by Micrometer meters such as `eventuate.cdc.polling.query`, `eventuate.cdc.polling.publishing`, and `eventuate.cdc.polling.marking`. Compare time spent querying, publishing, and updating rows. The polling published counter is incremented for selected rows before the status update completes. Verify individual delivery with outbox and consumer state. [Polling implementation](../../aha-event-cdc-connector-polling/src/main/java/com/kitaha/mica/event/cdc/local/polling/PollingDao.java)

## Preserve progress across restarts

Polling resumes from rows with `published = 0`. MySQL binlog uses the JDBC `offset_store` record keyed by the reader's offset store key. PostgreSQL WAL progress is tied to its configured replication slots. Preserve those records and slots through deployments. If the stored position is unavailable, verify which database log history is still available before selecting a recovery point. Earlier positions can replay messages, and later positions can skip them. [Reader and pipeline settings](cdc-reference.md)

## Review retention before enabling cleanup

Define a cleaner under `eventuate.cdc.cleaner.<name>.<field>`. Use `pipeline` to inherit a named pipeline's connection and schema, or `pipeline=default` to inherit the default pipeline. An independent cleaner connection uses `dataSourceUrl`, `dataSourceUserName`, `dataSourcePassword`, `dataSourceDriverClassName`, and optionally `eventuateSchema`.

- `messageCleaningEnabled` and `receivedMessageCleaningEnabled` both default to `false`.
- `messagesMaxAgeInSeconds` and `receivedMessagesMaxAgeInSeconds` each default to two days. `intervalInSeconds` defaults to 60.
- The cleaner targets `message` and `received_messages` in its configured schema. It uses `creation_time` as its deletion criterion, so old unpublished rows can be deleted too. Keep outbox cleanup disabled if a delayed publication could exceed the retention period.
- Removing `received_messages` records also removes the corresponding deduplication history. Set retention against expected outages and the oldest message you may replay.

[Cleaner settings](../../aha-event-cdc-connector-unified/src/main/java/com/kitaha/mica/event/cdc/connector/unified/pipeline/common/properties/MessageCleanerProperties.java) · [Cleaner implementation](../../aha-event-cdc-connector-unified/src/main/java/com/kitaha/mica/event/cdc/connector/unified/pipeline/MessageCleaner.java)
