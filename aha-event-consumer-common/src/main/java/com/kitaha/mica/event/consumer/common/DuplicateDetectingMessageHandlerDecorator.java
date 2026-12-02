package com.kitaha.mica.event.consumer.common;


import com.kitaha.mica.event.messaging.common.SubscriberIdAndMessage;
import com.kitaha.mica.event.messaging.consumer.BuiltInMessageHandlerDecoratorOrder;

public class DuplicateDetectingMessageHandlerDecorator implements MessageHandlerDecorator {

  private DuplicateMessageDetector duplicateMessageDetector;

  public DuplicateDetectingMessageHandlerDecorator(DuplicateMessageDetector duplicateMessageDetector) {
    this.duplicateMessageDetector = duplicateMessageDetector;
  }

  @Override
  public void accept(SubscriberIdAndMessage subscriberIdAndMessage, MessageHandlerDecoratorChain messageHandlerDecoratorChain) {
      duplicateMessageDetector.doWithMessage(subscriberIdAndMessage, () -> messageHandlerDecoratorChain.invokeNext(subscriberIdAndMessage));
  }

  @Override
  public int getOrder() {
    return BuiltInMessageHandlerDecoratorOrder.DUPLICATE_DETECTING_MESSAGE_HANDLER_DECORATOR;
  }
}
