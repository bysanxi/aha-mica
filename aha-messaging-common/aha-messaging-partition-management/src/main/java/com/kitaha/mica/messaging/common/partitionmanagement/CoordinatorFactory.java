package com.kitaha.mica.messaging.common.partitionmanagement;

import com.kitaha.mica.event.coordination.leadership.LeaderSelectedCallback;

import java.util.Set;
import java.util.function.Consumer;

public interface CoordinatorFactory {
  Coordinator makeCoordinator(String subscriberId,
                              Set<String> channels,
                              String subscriptionId,
                              Consumer<Assignment> assignmentUpdatedCallback,
                              String lockId,
                              LeaderSelectedCallback leaderSelected,
                              Runnable leaderRemoved);
}
