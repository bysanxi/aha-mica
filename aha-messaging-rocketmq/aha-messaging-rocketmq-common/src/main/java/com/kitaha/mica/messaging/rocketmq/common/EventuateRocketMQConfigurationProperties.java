package com.kitaha.mica.messaging.rocketmq.common;

import org.springframework.beans.factory.annotation.Value;

public class EventuateRocketMQConfigurationProperties {

  @Value("${rocketmq.name-server-address:#{null}}")
  private String nameServerAddress;

  public String getNameServerAddress() {
    return nameServerAddress;
  }
}
