package com.kitaha.mica.event.consumer.common;

import com.kitaha.mica.event.messaging.common.SubscriberIdAndMessage;

import java.util.function.BiConsumer;

/**
 * {@code MessageHandlerDecorator} class 消息处理的装饰器
 * <blockquote><pre>
 *     int getOrder(); // 返回装饰器在链表的顺序，用于排序。
 * </pre></blockquote>
 * @see com.kitaha.mica.event.consumer.common.PrePostReceiveMessageHandlerDecorator
 * @see com.kitaha.mica.spring.optimisticlocking.OptimisticLockingDecorator
 * @see com.kitaha.mica.event.consumer.common.DuplicateDetectingMessageHandlerDecorator
 * @see com.kitaha.mica.event.consumer.common.PrePostHandlerMessageHandlerDecorator
 */
public interface MessageHandlerDecorator extends BiConsumer<SubscriberIdAndMessage, MessageHandlerDecoratorChain> {
  int getOrder();
}
