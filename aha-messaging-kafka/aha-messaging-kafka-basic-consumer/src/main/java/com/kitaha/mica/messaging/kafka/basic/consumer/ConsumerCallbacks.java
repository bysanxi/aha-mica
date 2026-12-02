package com.kitaha.mica.messaging.kafka.basic.consumer;

public interface ConsumerCallbacks {
  void onTryCommitCallback();
  void onCommitedCallback();
  void onCommitFailedCallback();
}
