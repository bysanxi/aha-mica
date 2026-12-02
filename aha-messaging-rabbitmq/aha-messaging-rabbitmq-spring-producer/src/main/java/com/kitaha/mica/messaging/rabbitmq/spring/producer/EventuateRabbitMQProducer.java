package com.kitaha.mica.messaging.rabbitmq.spring.producer;

import com.rabbitmq.client.*;
import com.rabbitmq.client.impl.CredentialsProvider;
import com.rabbitmq.client.impl.DefaultCredentialsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeoutException;

public class EventuateRabbitMQProducer {
  private Logger logger = LoggerFactory.getLogger(getClass());

  private Connection connection;
  private Channel channel;

  public EventuateRabbitMQProducer(Address[] brokerAddresses, String username, String password) {

    ConnectionFactory factory = new ConnectionFactory();
    CredentialsProvider credentialsProvider = new DefaultCredentialsProvider(username, password);
    factory.setCredentialsProvider(credentialsProvider);
    try {
      logger.info("Creating channel/connection");
      connection = factory.newConnection(brokerAddresses);
      channel = connection.createChannel();
      logger.info("Created channel/connection");
    } catch (IOException | TimeoutException e) {
      logger.error("Creating channel/connection failed", e);
      throw new RuntimeException(e);
    }
  }

  public EventuateRabbitMQProducer(Address[] brokerAddresses) {

    ConnectionFactory factory = new ConnectionFactory();
    try {
      logger.info("Creating channel/connection");
      connection = factory.newConnection(brokerAddresses);
      channel = connection.createChannel();
      logger.info("Created channel/connection");
    } catch (IOException | TimeoutException e) {
      logger.error("Creating channel/connection failed", e);
      throw new RuntimeException(e);
    }
  }

  public CompletableFuture<?> send(String topic, String key, String body) {
    try {
      AMQP.BasicProperties bp = new AMQP.BasicProperties.Builder().headers(Collections.singletonMap("key", key)).build();

      channel.exchangeDeclare(topic, "fanout");
      channel.basicPublish(topic, key, bp, body.getBytes("UTF-8"));

    } catch (IOException e) {
      logger.error("sending message failed", e);
      throw new RuntimeException(e);
    }

    return CompletableFuture.completedFuture(null);
  }

  /*
  public CompletableFuture<?> send(String topic, String key, String body) {
    try {
      AMQP.BasicProperties bp = new AMQP.BasicProperties.Builder().headers(Collections.singletonMap("key", key)).build();

      // 启用发送者确认模式
      channel.confirmSelect();
      logger.info("Enables publisher acknowledgements on this channel");

      channel.exchangeDeclare(topic, "fanout");
//      channel.basicPublish(topic, key, bp, body.getBytes("UTF-8"));

      channel.addReturnListener((replyCode, replyText, exchange, routingKey, properties, body1) -> {
        logger.error("replyCode = {}, replyText ={}, exchange={}, routingKey={}, body={}",
                replyCode, replyText, exchange, routingKey, new String(body1));
        // 这里要向办法把消息重新发送，或者向办法让外面知道
      });
      channel.basicPublish(topic, key, true, bp, body.getBytes("UTF-8"));

      // 确认是否成功
      if(channel.waitForConfirms()) {
        logger.info("send success");
      } else {
        throw new RuntimeException(String.format("sending message failed due to message routing failure. topic:%s key: %s",
                topic, key));
      }
    } catch (IOException | InterruptedException e) {
      logger.error("sending message failed", e);
      throw new RuntimeException(e);
    }

    return CompletableFuture.completedFuture(null);
  }
*/

  public void close() {
    try {
      logger.info("Closing channel/connection");
      channel.close();
      connection.close();
      logger.info("Closed channel/connection");
    } catch (IOException | TimeoutException e) {
      logger.error("Closing channel/connection failed", e);
    }
  }
}
