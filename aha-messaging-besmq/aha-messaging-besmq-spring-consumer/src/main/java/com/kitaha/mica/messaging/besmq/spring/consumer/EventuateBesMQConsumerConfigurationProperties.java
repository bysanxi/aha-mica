package com.kitaha.mica.messaging.besmq.spring.consumer;

import com.kitaha.mica.messaging.besmq.spring.common.EventuateBesMQCommonConfigurationProperties;
import org.springframework.beans.factory.annotation.Value;

public class EventuateBesMQConsumerConfigurationProperties extends EventuateBesMQCommonConfigurationProperties {

  @Value("${eventuatelocal.zookeeper.connection.string}")
  private String zkUrl;

  @Value("${eventuate.besmq.partition.count:#{2}}")
  private int partitionCount;

  public String getZkUrl() {
    return zkUrl;
  }

  public int getPartitionCount() {
    return partitionCount;
  }
}
