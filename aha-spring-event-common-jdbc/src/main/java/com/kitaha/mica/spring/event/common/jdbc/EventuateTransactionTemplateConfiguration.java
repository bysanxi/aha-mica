package com.kitaha.mica.spring.event.common.jdbc;

import com.kitaha.mica.event.common.jdbc.EventuateTransactionTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class EventuateTransactionTemplateConfiguration {
  @Bean
  public EventuateTransactionTemplate eventuateTransactionTemplate(TransactionTemplate transactionTemplate) {
    return new EventuateSpringTransactionTemplate(transactionTemplate);
  }
}
