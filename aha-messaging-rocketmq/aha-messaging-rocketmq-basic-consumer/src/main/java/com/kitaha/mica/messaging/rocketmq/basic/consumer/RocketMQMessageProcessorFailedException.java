package com.kitaha.mica.messaging.rocketmq.basic.consumer;

public class RocketMQMessageProcessorFailedException extends RuntimeException {
  public RocketMQMessageProcessorFailedException(Throwable t) {
    super(t);
  }
}
