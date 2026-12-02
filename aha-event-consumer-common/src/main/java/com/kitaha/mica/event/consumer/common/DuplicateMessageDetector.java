package com.kitaha.mica.event.consumer.common;


import com.kitaha.mica.event.messaging.common.SubscriberIdAndMessage;

public interface DuplicateMessageDetector {
  boolean isDuplicate(String consumerId, String messageId);
  void doWithMessage(SubscriberIdAndMessage subscriberIdAndMessage, Runnable callback);
}
