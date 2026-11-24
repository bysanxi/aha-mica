# MySQL binary log events

English | [简体中文](binlog.zh-CN.md)

The MySQL binlog reader uses the binary log to follow changes to the outbox. When troubleshooting, inspect the log file and position reported by the CDC reader. [CDC deployment and configuration](docs/deployment/cdc.md)

## Common events

- `QUERY_EVENT` records SQL text, such as `BEGIN`, DDL statements, and DML statements written using statement-based logging.
- `WRITE_ROWS_EVENT`, `UPDATE_ROWS_EVENT`, and `DELETE_ROWS_EVENT` represent inserts, updates, and deletes in row-based logging. The columns in the before and after images depend on the `binlog_row_image` setting.
- `TABLE_MAP_EVENT` describes the table associated with a row event.
- `ROTATE_EVENT` identifies the next binary log file and its starting position.

List the events and their positions from a MySQL session.

```sql
SHOW BINLOG EVENTS IN 'mysql-bin.000021';
```

Decode row events from a local log file for inspection.

```sh
mysqlbinlog -vv --base64-output=DECODE-ROWS mysql-bin.000021
```

[MySQL reference manual on row event display](https://dev.mysql.com/doc/refman/8.0/en/mysqlbinlog-row-events.html)
