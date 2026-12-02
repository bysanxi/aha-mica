package com.kitaha.mica.event.consumer.common;

import com.kitaha.mica.event.messaging.common.SubscriberIdAndMessage;

public interface MessageHandlerDecoratorChain {
  void invokeNext(SubscriberIdAndMessage subscriberIdAndMessage);
}
