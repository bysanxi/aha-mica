package com.kitaha.mica.event.cdc.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class, DataSourceTransactionManagerAutoConfiguration.class},
        excludeName = "org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration")
public class EventuateCdcServiceMain {

    public static void main(String[] args) {
        SpringApplication.run(EventuateCdcServiceMain.class, args);
    }
}
