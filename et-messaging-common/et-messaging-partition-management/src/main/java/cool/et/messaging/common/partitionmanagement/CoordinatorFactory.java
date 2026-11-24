package cool.et.messaging.common.partitionmanagement;

import cool.et.mica.event.coordination.leadership.LeaderSelectedCallback;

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
