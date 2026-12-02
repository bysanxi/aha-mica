package com.kitaha.mica.event.spring.messaging.consumer.jdbc;

import com.kitaha.mica.event.common.jdbc.EventuateJdbcStatementExecutor;
import com.kitaha.mica.event.common.jdbc.EventuateSchema;
import com.kitaha.mica.event.common.jdbc.EventuateTransactionTemplate;
import com.kitaha.mica.event.common.jdbc.sqldialect.SqlDialectSelector;
import com.kitaha.mica.event.consumer.common.DuplicateMessageDetector;
import com.kitaha.mica.event.messaging.consumer.jdbc.SqlTableBasedDuplicateMessageDetector;
import com.kitaha.mica.spring.event.common.jdbc.EventuateCommonJdbcOperationsConfiguration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(EventuateCommonJdbcOperationsConfiguration.class)
@ConditionalOnMissingBean(DuplicateMessageDetector.class)
public class TramConsumerJdbcAutoConfiguration {

    @Value("${spring.datasource.driver-class-name}")
    private String driver;

    @Bean
    public DuplicateMessageDetector duplicateMessageDetector(EventuateSchema eventuateSchema,
                                                             SqlDialectSelector sqlDialectSelector,
                                                             EventuateJdbcStatementExecutor eventuateJdbcStatementExecutor,
                                                             EventuateTransactionTemplate eventuateTransactionTemplate) {
        return new SqlTableBasedDuplicateMessageDetector(eventuateSchema,
                sqlDialectSelector.getDialect(driver),
                eventuateJdbcStatementExecutor,
                eventuateTransactionTemplate);
    }

}

