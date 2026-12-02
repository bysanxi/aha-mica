package com.kitaha.mica.messaging.besmq.spring.consumer;

import com.kitaha.mica.messaging.common.partitionmanagement.CommonMessageConsumer;
import com.kitaha.mica.messaging.common.partitionmanagement.CoordinatorFactory;
import com.kitaha.mica.messaging.common.partitionmanagement.SubscriptionLeaderHook;
import com.kitaha.mica.messaging.common.partitionmanagement.SubscriptionLifecycleHook;
//import com.besmq.client.Address;
//import com.besmq.client.Connection;
//import com.besmq.client.ConnectionFactory;
//import com.besmq.client.impl.CredentialsProvider;
//import com.besmq.client.impl.DefaultCredentialsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

public class MessageConsumerBesMQImpl implements CommonMessageConsumer {

  private Logger logger = LoggerFactory.getLogger(getClass());

  public final String id = UUID.randomUUID().toString();

  public final String consumerId;
  private Supplier<String> subscriptionIdSupplier;

  private CoordinatorFactory coordinatorFactory;
//  private Connection connection;
  private int partitionCount;
//  private Address[] brokerAddresses;

  private ConcurrentLinkedQueue<Subscription> subscriptions = new ConcurrentLinkedQueue<>();

  public MessageConsumerBesMQImpl(CoordinatorFactory coordinatorFactory,
//                                     Address[] brokerAddresses,
                                     int partitionCount) {
    this(() -> UUID.randomUUID().toString(),
            UUID.randomUUID().toString(),
            coordinatorFactory,
//            brokerAddresses,
            partitionCount);
  }

  public MessageConsumerBesMQImpl(CoordinatorFactory coordinatorFactory,
//                                     Address[] brokerAddresses,
                                     int partitionCount,
                                     String username,
                                     String password) {
    this(() -> UUID.randomUUID().toString(),
            UUID.randomUUID().toString(),
            coordinatorFactory,
//            brokerAddresses,
            partitionCount,
            username,
            password);
  }

  public MessageConsumerBesMQImpl(Supplier<String> subscriptionIdSupplier,
                                     String consumerId,
                                     CoordinatorFactory coordinatorFactory,
//                                     Address[] brokerAddresses,
                                     int partitionCount) {

    this.subscriptionIdSupplier = subscriptionIdSupplier;
    this.consumerId = consumerId;
    this.coordinatorFactory = coordinatorFactory;
    this.partitionCount = partitionCount;
//    this.brokerAddresses = brokerAddresses;

    prepareBesMQConnection();

    logger.info("consumer {} created and ready to subscribe", id);
  }

  public MessageConsumerBesMQImpl(Supplier<String> subscriptionIdSupplier,
                                     String consumerId,
                                     CoordinatorFactory coordinatorFactory,
//                                     Address[] brokerAddresses,
                                     int partitionCount,
                                     String username,
                                     String password) {

    this.subscriptionIdSupplier = subscriptionIdSupplier;
    this.consumerId = consumerId;
    this.coordinatorFactory = coordinatorFactory;
    this.partitionCount = partitionCount;
//    this.brokerAddresses = brokerAddresses;

    prepareBesMQConnection();

    logger.info("consumer {} created and ready to subscribe", id);
  }

  public void setSubscriptionLifecycleHook(SubscriptionLifecycleHook subscriptionLifecycleHook) {
    subscriptions.forEach(subscription -> subscription.setSubscriptionLifecycleHook(subscriptionLifecycleHook));
  }

  public void setLeaderHook(SubscriptionLeaderHook leaderHook) {
    subscriptions.forEach(subscription -> subscription.setLeaderHook(leaderHook));
  }

  private void prepareBesMQConnection() {
    throw new UnsupportedOperationException("BESMQ transport is unavailable");
//    ConnectionFactory factory = new ConnectionFactory();
//    try {
//      logger.info("Creating connection");
//      connection = factory.newConnection(brokerAddresses);
//      logger.info("Created connection");
//    } catch (IOException | TimeoutException e) {
//      logger.error("Creating connection failed", e);
//      throw new RuntimeException(e);
//    }
  }

  private void prepareBesMQConnectionWithCredential(/*CredentialsProvider credentialsProvider*/) {
//    ConnectionFactory factory = new ConnectionFactory();
//    factory.setCredentialsProvider(credentialsProvider);
//    try {
//      logger.info("Creating connection");
//      connection = factory.newConnection(brokerAddresses);
//      logger.info("Created connection");
//    } catch (IOException | TimeoutException e) {
//      logger.error("Creating connection failed", e);
//      throw new RuntimeException(e);
//    }
  }

  public Subscription subscribe(String subscriberId, Set<String> channels, BesMQMessageHandler handler) {
//    logger.info("consumer {} with subscriberId {} is subscribing to channels {}", id, subscriberId, channels);
//
//    Subscription subscription = new Subscription(coordinatorFactory,
//            consumerId,
//            subscriptionIdSupplier.get(),
//            connection,
//            subscriberId,
//            channels,
//            partitionCount,
//            (message, acknowledgeCallback) -> handleMessage(subscriberId, handler, message, acknowledgeCallback));
//
//
//    subscriptions.add(subscription);
//
//    subscription.setClosingCallback(() -> subscriptions.remove(subscription));
//
//    logger.info("consumer {} with subscriberId {} subscribed to channels {}", id, subscriberId, channels);
//    return subscription;
    return null;
  }

  private void handleMessage(String subscriberId, BesMQMessageHandler handler, BesMQMessage message, Runnable acknowledgeCallback) {
    try {
      handler.accept(message);
      logger.info("consumer {} with subscriberId {} handled message {}", id, subscriberId, message);
    } catch (Throwable t) {
      logger.info("consumer {} with subscriberId {} got exception when tried to handle message {}", id, subscriberId, message);
      logger.info("Got exception ", t);
      throw new RuntimeException(t);
    }

    acknowledgeCallback.run();
  }

  @Override
  public void close() {
//    logger.info("consumer {} is closing", id);
//
//    subscriptions.forEach(Subscription::close);
//
//    try {
//      logger.info("Closing connection");
//      connection.close();
//      logger.info("Closed connection");
//    } catch (IOException e) {
//      logger.error("Closing connection failed", e);
//    }

    logger.info("consumer {} is closed", id);
  }

  public String getId() {
    return consumerId;
  }
}
