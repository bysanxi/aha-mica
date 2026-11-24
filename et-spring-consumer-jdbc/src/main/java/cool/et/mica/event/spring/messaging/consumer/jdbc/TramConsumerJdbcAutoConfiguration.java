package cool.et.mica.event.spring.messaging.consumer.jdbc;

import cool.et.mica.event.common.jdbc.EventuateJdbcStatementExecutor;
import cool.et.mica.event.common.jdbc.EventuateSchema;
import cool.et.mica.event.common.jdbc.EventuateTransactionTemplate;
import cool.et.mica.event.common.jdbc.sqldialect.SqlDialectSelector;
import cool.et.mica.event.consumer.common.DuplicateMessageDetector;
import cool.et.mica.event.messaging.consumer.jdbc.SqlTableBasedDuplicateMessageDetector;
import cool.et.mica.spring.event.common.jdbc.EventuateCommonJdbcOperationsConfiguration;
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
                sqlDialectSelector.getDialect(driver).getCurrentTimeInMillisecondsExpression(),
                eventuateJdbcStatementExecutor,
                eventuateTransactionTemplate);
    }

}

