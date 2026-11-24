package cool.et.mica.event.consumer.common;

import cool.et.mica.event.messaging.common.SubscriberIdAndMessage;

import java.util.function.BiConsumer;

/**
 * {@code MessageHandlerDecorator} class 消息处理的装饰器
 * <blockquote><pre>
 *     int getOrder(); // 返回装饰器在链表的顺序，用于排序。
 * </pre></blockquote>
 * @see cool.et.mica.event.consumer.common.PrePostReceiveMessageHandlerDecorator
 * @see cool.et.mica.spring.optimisticlocking.OptimisticLockingDecorator
 * @see cool.et.mica.event.consumer.common.DuplicateDetectingMessageHandlerDecorator
 * @see cool.et.mica.event.consumer.common.PrePostHandlerMessageHandlerDecorator
 */
public interface MessageHandlerDecorator extends BiConsumer<SubscriberIdAndMessage, MessageHandlerDecoratorChain> {
  int getOrder();
}
