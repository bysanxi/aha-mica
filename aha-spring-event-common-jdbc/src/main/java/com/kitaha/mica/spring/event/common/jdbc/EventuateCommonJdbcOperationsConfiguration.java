package com.kitaha.mica.spring.event.common.jdbc;

import com.kitaha.mica.event.common.jdbc.EventuateCommonJdbcOperations;
import com.kitaha.mica.event.common.jdbc.EventuateJdbcOperationsUtils;
import com.kitaha.mica.event.common.jdbc.EventuateJdbcStatementExecutor;
import com.kitaha.mica.event.common.jdbc.OutboxPartitioningSpec;
import com.kitaha.mica.event.common.jdbc.sqldialect.EventuateSqlDialect;
import com.kitaha.mica.event.common.jdbc.sqldialect.SqlDialectSelector;
import com.kitaha.mica.spring.event.common.common.jdbc.EventuateSchemaConfiguration;
import com.kitaha.mica.spring.event.common.common.jdbc.sqldialect.SqlDialectConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@Import({EventuateSchemaConfiguration.class,
        SqlDialectConfiguration.class,
        EventuateTransactionTemplateConfiguration.class})
public class EventuateCommonJdbcOperationsConfiguration {


  @Autowired(required = false)
  private OutboxPartitioningSpec outboxPartitioningSpec = OutboxPartitioningSpec.DEFAULT;

  @Bean
  public EventuateJdbcStatementExecutor eventuateJdbcStatementExecutor(JdbcTemplate jdbcTemplate) {
    return new EventuateSpringJdbcStatementExecutor(jdbcTemplate);
  }

  @Bean
  public EventuateCommonJdbcOperations eventuateCommonJdbcOperations(EventuateJdbcStatementExecutor eventuateJdbcStatementExecutor,
                                                                     SqlDialectSelector sqlDialectSelector,
                                                                     @Value("${spring.datasource.driver-class-name}") String driver) {
    EventuateSqlDialect eventuateSqlDialect = sqlDialectSelector.getDialect(driver);

    return new EventuateCommonJdbcOperations(new EventuateJdbcOperationsUtils(eventuateSqlDialect),
            eventuateJdbcStatementExecutor, eventuateSqlDialect, outboxPartitioningSpec);
  }
}
