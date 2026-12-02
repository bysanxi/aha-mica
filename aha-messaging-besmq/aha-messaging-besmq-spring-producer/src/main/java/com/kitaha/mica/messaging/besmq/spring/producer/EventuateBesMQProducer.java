package com.kitaha.mica.messaging.besmq.spring.producer;

//import com.besmq.client.*;
//import com.besmq.client.impl.CredentialsProvider;
//import com.besmq.client.impl.DefaultCredentialsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeoutException;

public class EventuateBesMQProducer {
  private Logger logger = LoggerFactory.getLogger(getClass());

//  private Connection connection;
//  private Channel channel;

  public EventuateBesMQProducer(/*Address[] brokerAddresses,*/ String username, String password) {
//
//    ConnectionFactory factory = new ConnectionFactory();
//    CredentialsProvider credentialsProvider = new DefaultCredentialsProvider(username, password);
//    factory.setCredentialsProvider(credentialsProvider);
//    try {
//      logger.info("Creating channel/connection");
//      connection = factory.newConnection(brokerAddresses);
//      channel = connection.createChannel();
//      logger.info("Created channel/connection");
//    } catch (IOException | TimeoutException e) {
//      logger.error("Creating channel/connection failed", e);
//      throw new RuntimeException(e);
//    }
  }

  public EventuateBesMQProducer(/*Address[] brokerAddresses*/) {
//
//    ConnectionFactory factory = new ConnectionFactory();
//    try {
//      logger.info("Creating channel/connection");
//      connection = factory.newConnection(brokerAddresses);
//      channel = connection.createChannel();
//      logger.info("Created channel/connection");
//    } catch (IOException | TimeoutException e) {
//      logger.error("Creating channel/connection failed", e);
//      throw new RuntimeException(e);
//    }
  }

  public CompletableFuture<?> send(String topic, String key, String body) {
//    try {
//      AMQP.BasicProperties bp = new AMQP.BasicProperties.Builder().headers(Collections.singletonMap("key", key)).build();
//
//      channel.exchangeDeclare(topic, "fanout");
//      channel.basicPublish(topic, key, bp, body.getBytes("UTF-8"));
//
//    } catch (IOException e) {
//      logger.error("sending message failed", e);
//      throw new RuntimeException(e);
//    }

    return CompletableFuture.failedFuture(new UnsupportedOperationException("BESMQ transport is unavailable"));
  }

  public void close() {
//    try {
//      logger.info("Closing channel/connection");
//      channel.close();
//      connection.close();
//      logger.info("Closed channel/connection");
//    } catch (IOException | TimeoutException e) {
//      logger.error("Closing channel/connection failed", e);
//    }
  }
}
