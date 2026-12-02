package com.kitaha.mica.event.cdc.local.db.log.common;

import com.kitaha.mica.event.cdc.local.common.BinlogEntryReader;
import com.kitaha.mica.event.cdc.local.common.CdcMonitoringDao;
import com.kitaha.mica.event.common.jdbc.EventuateSchema;
import com.kitaha.mica.event.common.jdbc.JdbcUrl;
import com.kitaha.mica.event.common.jdbc.JdbcUrlParser;
import com.kitaha.mica.event.local.BinlogFileOffset;
import io.micrometer.core.instrument.MeterRegistry;

import javax.sql.DataSource;
import java.util.Optional;

public abstract class DbLogClient extends BinlogEntryReader {

    protected String dbUserName;
    protected String dbPassword;
    protected String host;
    protected int port;
    protected DbLogMetrics dbLogMetrics;
    protected String dataSourceUrl;
    private boolean checkEntriesForDuplicates;
    protected volatile boolean connected;
    protected CdcMonitoringDao cdcMonitoringDao;

    public DbLogClient(MeterRegistry meterRegistry,
                       String dbUserName,
                       String dbPassword,
                       String dataSourceUrl,
                       DataSource dataSource,
                       String readerName,
                       long replicationLagMeasuringIntervalInMilliseconds,
                       int monitoringRetryIntervalInMilliseconds,
                       int monitoringRetryAttempts,
                       EventuateSchema monitoringSchema,
                       Long outboxId) {

        super(meterRegistry,
                dataSource,
                readerName,
                outboxId);

        cdcMonitoringDao = new CdcMonitoringDao(dataSource,
                monitoringSchema,
                monitoringRetryIntervalInMilliseconds,
                monitoringRetryAttempts);

        dbLogMetrics = new DbLogMetrics(meterRegistry,
                cdcMonitoringDao,
                readerName,
                replicationLagMeasuringIntervalInMilliseconds);

        this.dbUserName = dbUserName;
        this.dbPassword = dbPassword;
        this.dataSourceUrl = dataSourceUrl;

        JdbcUrl jdbcUrl = JdbcUrlParser.parse(dataSourceUrl);
        host = jdbcUrl.getHost();
        port = jdbcUrl.getPort();
    }

    public boolean isConnected() {
        return connected;
    }

    protected boolean shouldSkipEntry(Optional<BinlogFileOffset> startingBinlogFileOffset, BinlogFileOffset offset) {
        if (checkEntriesForDuplicates) {
            if (startingBinlogFileOffset.isPresent()) {
                BinlogFileOffset startingOffset = startingBinlogFileOffset.get();

                if (startingOffset.isSameOrAfter(offset)) {
                    return true;
                }
            }

            checkEntriesForDuplicates = false;
        }

        return false;
    }

    @Override
    public void start() {
        checkEntriesForDuplicates = true;
        super.start();
        dbLogMetrics.start();
    }

    @Override
    protected void stopMetrics() {
        super.stopMetrics();
        dbLogMetrics.stop();
    }

    protected void onConnected() {
        dbLogMetrics.onConnected();
        connected = true;
    }

    protected void onDisconnected() {
        dbLogMetrics.onDisconnected();
        connected = false;
    }
}

