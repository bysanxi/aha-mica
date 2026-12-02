package com.kitaha.mica.event.messaging.consumer.jdbc;

import com.kitaha.mica.event.common.jdbc.EventuateDuplicateKeyException;
import com.kitaha.mica.event.common.jdbc.EventuateJdbcStatementExecutor;
import com.kitaha.mica.event.common.jdbc.EventuateSchema;
import com.kitaha.mica.event.common.jdbc.EventuateTransactionTemplate;
import com.kitaha.mica.event.common.jdbc.sqldialect.EventuateSqlDialect;
import com.kitaha.mica.event.consumer.common.DuplicateMessageDetector;
import com.kitaha.mica.event.messaging.common.SubscriberIdAndMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SqlTableBasedDuplicateMessageDetector implements DuplicateMessageDetector {
    private Logger logger = LoggerFactory.getLogger(getClass());

    private final String table;
    private String currentTimeInMillisecondsSql;
    private EventuateJdbcStatementExecutor eventuateJdbcStatementExecutor;
    private EventuateTransactionTemplate eventuateTransactionTemplate;

    public SqlTableBasedDuplicateMessageDetector(EventuateSchema eventuateSchema,
                                                 String currentTimeInMillisecondsSql,
                                                 EventuateJdbcStatementExecutor eventuateJdbcStatementExecutor,
                                                 EventuateTransactionTemplate eventuateTransactionTemplate) {
        this(eventuateSchema.qualifyTable("received_messages"), currentTimeInMillisecondsSql,
                eventuateJdbcStatementExecutor, eventuateTransactionTemplate);
    }

    public SqlTableBasedDuplicateMessageDetector(EventuateSchema eventuateSchema,
                                                 EventuateSqlDialect dialect,
                                                 EventuateJdbcStatementExecutor eventuateJdbcStatementExecutor,
                                                 EventuateTransactionTemplate eventuateTransactionTemplate) {
        this(eventuateSchema.qualifyTable("received_messages", dialect::getIdentifierQuoteString),
                dialect.getCurrentTimeInMillisecondsExpression(), eventuateJdbcStatementExecutor, eventuateTransactionTemplate);
    }

    private SqlTableBasedDuplicateMessageDetector(String table,
                                                  String currentTimeInMillisecondsSql,
                                                  EventuateJdbcStatementExecutor eventuateJdbcStatementExecutor,
                                                  EventuateTransactionTemplate eventuateTransactionTemplate) {
        this.table = table;
        this.currentTimeInMillisecondsSql = currentTimeInMillisecondsSql;
        this.eventuateJdbcStatementExecutor = eventuateJdbcStatementExecutor;
        this.eventuateTransactionTemplate = eventuateTransactionTemplate;
    }

    @Override
    public boolean isDuplicate(String consumerId, String messageId) {
        try {
            eventuateJdbcStatementExecutor.update(String.format("insert into %s(consumer_id, message_id, creation_time) values(?, ?, %s)",
                            table,
                            currentTimeInMillisecondsSql),
                    consumerId,
                    messageId);

            return false;
        } catch (EventuateDuplicateKeyException e) {
            logger.info("Message duplicate: consumerId = {}, messageId = {}", consumerId, messageId);
            return true;
        }
    }

    @Override
    public void doWithMessage(SubscriberIdAndMessage subscriberIdAndMessage, Runnable callback) {
        eventuateTransactionTemplate.executeInTransaction(() -> {
            if (!isDuplicate(subscriberIdAndMessage.getSubscriberId(), subscriberIdAndMessage.getMessage().getId()))
                callback.run();
            return null;
        });
    }
}

