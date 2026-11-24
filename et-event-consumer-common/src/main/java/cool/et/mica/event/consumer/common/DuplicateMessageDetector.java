package cool.et.mica.event.consumer.common;


import cool.et.mica.event.messaging.common.SubscriberIdAndMessage;

public interface DuplicateMessageDetector {
  boolean isDuplicate(String consumerId, String messageId);
  void doWithMessage(SubscriberIdAndMessage subscriberIdAndMessage, Runnable callback);
}
