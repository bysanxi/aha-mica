package com.kitaha.mica.spring.optimisticlocking;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;

@Configuration
@EnableRetry
public class OptimisticLockingDecoratorConfiguration {
    @Bean
    public OptimisticLockingDecorator optimisticLockingDecorator() {
        return new OptimisticLockingDecorator();
    }
}

