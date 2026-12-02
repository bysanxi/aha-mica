package com.kitaha.mica.spring.event.common.common.jdbc.sqldialect;

import com.kitaha.mica.event.common.jdbc.sqldialect.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;

@Configuration
public class SqlDialectConfiguration {

    @Bean
    public MySqlDialect mySqlDialect() {
        return new MySqlDialect();
    }

    @Bean
    public PostgresDialect postgreSQLDialect() {
        return new PostgresDialect();
    }

    @Bean
    public MsSqlDialect msSqlDialect() {
        return new MsSqlDialect();
    }

    @Bean
    @ConditionalOnProperty(prefix = "spring.datasource.vastbase", name = "enable", havingValue = "true")
    public VastbaseDialect vastbaseDialect() {
        return new VastbaseDialect();
    }

    @Bean
    public DamengDialect damengDialect() {
        return new DamengDialect();
    }

    @Bean
    public DefaultEventuateSqlDialect defaultSqlDialect(@Value("${eventuate.current.time.in.milliseconds.sql:#{null}}") String customCurrentTimeInMillisecondsExpression) {
        return new DefaultEventuateSqlDialect(customCurrentTimeInMillisecondsExpression);
    }

    @Bean
    public SqlDialectSelector sqlDialectSelector(Collection<EventuateSqlDialect> dialects) {
        return new SqlDialectSelector(dialects);
    }
}
