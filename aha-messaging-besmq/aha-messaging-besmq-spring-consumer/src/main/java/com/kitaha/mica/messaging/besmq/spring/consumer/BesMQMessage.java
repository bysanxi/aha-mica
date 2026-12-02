package com.kitaha.mica.messaging.besmq.spring.consumer;

public class BesMQMessage {
  private String payload;

  public BesMQMessage(String payload) {
    this.payload = payload;
  }

  public String getPayload() {
    return payload;
  }
}
