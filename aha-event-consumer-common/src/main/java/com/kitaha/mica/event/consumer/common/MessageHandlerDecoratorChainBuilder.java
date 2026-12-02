package com.kitaha.mica.event.consumer.common;

import com.kitaha.mica.event.messaging.common.SubscriberIdAndMessage;

import java.util.LinkedList;
import java.util.List;
import java.util.function.Consumer;

/**
 * {@code MessageHandlerDecoratorChainBuilder} class 消息处理的装饰器链表
 * <P>从头至尾递归调用{@code MessageHandlerDecorator}</P>
 * <P>顺序依次为：
 * <blockquote><pre>
 *     PRE_POST_RECEIVE_MESSAGE_HANDLER_DECORATOR = 100;     // 接收消息
 *     DUPLICATE_DETECTING_MESSAGE_HANDLER_DECORATOR = 200;  // 重新消息检测
 *     PRE_POST_HANDLER_MESSAGE_HANDLER_DECORATOR = 300;     // 消息处理
 * </pre></blockquote>
 * @see com.kitaha.mica.event.messaging.consumer.BuiltInMessageHandlerDecoratorOrder
 * @see com.kitaha.mica.event.consumer.common.MessageHandlerDecorator
 */
public class MessageHandlerDecoratorChainBuilder {

  private final List<MessageHandlerDecorator> handlers = new LinkedList<>();

  private void add(MessageHandlerDecorator smh) {
    this.handlers.add(smh);
  }

  public MessageHandlerDecoratorChainBuilder andThen(MessageHandlerDecorator smh) {
    this.add(smh);
    return this;
  }

  public MessageHandlerDecoratorChain andFinally(Consumer<SubscriberIdAndMessage> consumer) {
    return buildChain(handlers, consumer);
  }

  private MessageHandlerDecoratorChain buildChain(List<MessageHandlerDecorator> handlers, Consumer<SubscriberIdAndMessage> consumer) {
    if  (handlers.isEmpty())
      return consumer::accept;
    else {
      MessageHandlerDecorator head = handlers.get(0);
      List<MessageHandlerDecorator> tail = handlers.subList(1, handlers.size());
      return subscriberIdAndMessage -> head.accept(subscriberIdAndMessage, buildChain(tail, consumer));
    }
  }
}
