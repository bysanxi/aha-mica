package com.kitaha.mica.event.cdc.local.common;

import com.kitaha.mica.event.common.jdbc.EventuateSchema;
import com.kitaha.mica.event.common.jdbc.SchemaAndTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

public class CdcMonitoringDao {

    protected Logger logger = LoggerFactory.getLogger(getClass());

    private JdbcTemplate jdbcTemplate;
    private EventuateSchema eventuateSchema;
    private int monitoringRetryIntervalInMilliseconds;
    private int monitoringRetryAttempts;

    public CdcMonitoringDao(DataSource dataSource,
                            EventuateSchema eventuateSchema,
                            int monitoringRetryIntervalInMilliseconds,
                            int monitoringRetryAttempts) {
        jdbcTemplate = new JdbcTemplate(dataSource);
        this.eventuateSchema = eventuateSchema;
        this.monitoringRetryIntervalInMilliseconds = monitoringRetryIntervalInMilliseconds;
        this.monitoringRetryAttempts = monitoringRetryAttempts;
    }


    public void update(String readerName) {

        DaoUtils.handleConnectionLost(
                monitoringRetryAttempts,
                monitoringRetryIntervalInMilliseconds,
                () -> {
                    String table = eventuateSchema.qualifyTable("cdc_monitoring", () -> jdbcTemplate.execute(
                            (ConnectionCallback<String>) connection -> connection.getMetaData().getIdentifierQuoteString()));
                    int rows = jdbcTemplate.update(String.format("update %s set last_time = ? where reader_id = ?",
                            table), System.currentTimeMillis(), readerName);

                    if (rows == 0) {
                        jdbcTemplate.update(String.format("insert into %s (reader_id, last_time) values (?, ?)",
                                table), readerName, System.currentTimeMillis());
                    }

                    return null;
                },
                () -> {});
    }

    public SchemaAndTable getMonitoringSchemaAndTable() {
        return new SchemaAndTable(eventuateSchema.getEventuateDatabaseSchema(), "cdc_monitoring");
    }

    public boolean isMonitoringTableChange(String changeSchema, String changeTable) {
        SchemaAndTable expectedSchemaAndTable =
                new SchemaAndTable(eventuateSchema.getEventuateDatabaseSchema(), "cdc_monitoring");

        return expectedSchemaAndTable.equals(new SchemaAndTable(changeSchema, changeTable));
    }

}

