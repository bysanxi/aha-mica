package com.kitaha.mica.messaging.common.partitionmanagement;

public interface SubscriptionLeaderHook {
  void leaderUpdated(Boolean leader, String subscriptionId);
}
