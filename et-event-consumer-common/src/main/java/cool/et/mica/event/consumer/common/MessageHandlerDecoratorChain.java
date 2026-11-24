package cool.et.mica.event.consumer.common;

import cool.et.mica.event.messaging.common.SubscriberIdAndMessage;

public interface MessageHandlerDecoratorChain {
  void invokeNext(SubscriberIdAndMessage subscriberIdAndMessage);
}
