# MySQL binlog 事件

[English](binlog.md) | 简体中文

MySQL binlog Reader 通过二进制日志跟踪发件箱的变更。排查时可以查看 CDC Reader 报告的日志文件和位置。[CDC 部署与配置](docs/deployment/cdc.zh-CN.md)

## 常见事件

- `QUERY_EVENT` 保存 SQL 文本，例如 `BEGIN`、DDL 语句，以及使用语句格式记录的 DML 语句。
- `WRITE_ROWS_EVENT`、`UPDATE_ROWS_EVENT` 和 `DELETE_ROWS_EVENT` 分别表示行格式下的数据插入、更新和删除。变更前后镜像包含哪些列，取决于 `binlog_row_image` 的设置。
- `TABLE_MAP_EVENT` 描述行事件所关联的表。
- `ROTATE_EVENT` 标识下一个 binlog 文件及其起始位置。

在 MySQL 会话中查看事件和日志位置。

```sql
SHOW BINLOG EVENTS IN 'mysql-bin.000021';
```

从本地日志文件解码行事件以便查看。

```sh
mysqlbinlog -vv --base64-output=DECODE-ROWS mysql-bin.000021
```

[MySQL 行事件显示手册](https://dev.mysql.com/doc/refman/8.0/en/mysqlbinlog-row-events.html)
