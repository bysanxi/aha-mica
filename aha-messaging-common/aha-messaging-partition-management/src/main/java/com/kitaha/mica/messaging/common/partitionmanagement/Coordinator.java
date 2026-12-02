package com.kitaha.mica.messaging.common.partitionmanagement;

import com.kitaha.mica.event.coordination.leadership.EventuateLeaderSelector;
import com.kitaha.mica.event.coordination.leadership.LeaderSelectedCallback;
import com.kitaha.mica.event.coordination.leadership.LeaderSelectorFactory;
import com.kitaha.mica.event.coordination.leadership.LeadershipController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Coordinator {
  private Logger logger = LoggerFactory.getLogger(getClass());

  private final String subscriptionId;
  private final String subscriberId;
  private Set<String> channels;
  private int partitionCount;
  private GroupMember groupMember;
  private MemberGroupManagerFactory memberGroupManagerFactory;
  private AssignmentListener assignmentListener;
  private EventuateLeaderSelector leaderSelector;
  private AssignmentManager assignmentManager;
  private MemberGroupManager memberGroupManager;
  private PartitionManager partitionManager;
  private Set<String> previousGroupMembers;
  private LeaderSelectedCallback leaderSelected;
  private Runnable leaderRemoved;

  public Coordinator(String subscriptionId,
                     String subscriberId,
                     Set<String> channels,
                     int partitionCount,
                     GroupMemberFactory groupMemberFactory,
                     MemberGroupManagerFactory memberGroupManagerFactory,
                     AssignmentManager assignmentManager,
                     AssignmentListenerFactory assignmentListenerFactory,
                     LeaderSelectorFactory leaderSelectorFactory,
                     Consumer<Assignment> assignmentUpdatedCallback,
                     String lockId,
                     LeaderSelectedCallback leaderSelected,
                     Runnable leaderRemoved) {

    this.leaderSelected = leaderSelected;
    this.leaderRemoved = leaderRemoved;
    this.subscriptionId = subscriptionId;
    this.subscriberId = subscriberId;
    this.channels = channels;
    this.partitionCount = partitionCount;
    this.assignmentManager = assignmentManager;
    this.memberGroupManagerFactory = memberGroupManagerFactory;

    // 创建一个本节点订阅分配到的队列的映射，初始映射为empty
    // 先初始化本节点的分配数据结构(数据初始为empty），在选举成功后，由主分配好对应的队列后再填充数据
    createInitialAssignments();
    // 创建一个本节点的分组成员
    groupMember = groupMemberFactory.create(subscriberId, subscriptionId);
    // 创建一个本节点的分配的监视器，用于检查分配的变化
    assignmentListener = assignmentListenerFactory.create(subscriberId, subscriptionId, assignmentUpdatedCallback);

    leaderSelector = leaderSelectorFactory.create(lockId,
            String.format("[subscriberId: %s, subscriptionId: %s]", subscriberId, subscriptionId),
            this::onLeaderSelected,
            this::onLeaderRemoved);

    leaderSelector.start();
  }

  /**
   * 根据通道名称，创建通道对应的分配。
   * 初始为empty，eg.
   * <blockquote><pre>
   * com.kitaha.mica.domain.Post=[] // 初始为empty: []
   * </blockquote></pre>
   * <b>key:   路径:分组id:成员id</b>
   * <blockquote><pre>
   * eventuate-tram:group:member:assignment:%s:%s", groupId, memberId
   * </blockquote></pre>
   * <b>value:</b>
   * <blockquote><pre>
   * {
   *   "channels": [
   *     "com.kitaha.mica.domain.Post"
   *   ],
   *   "partitionAssignmentsByChannel": {
   *     "com.kitaha.mica.domain.Post": [
   *
   *     ]
   *   }
   * }
   * </blockquote></pre>
   */
  private void createInitialAssignments() {
    try {
      logger.info("Creating initial assignments");
      Map<String, Set<Integer>> partitionAssignmentsByChannel = new HashMap<>();
      channels.forEach(channel -> partitionAssignmentsByChannel.put(channel, new HashSet<>()));
      Assignment assignment = new Assignment(channels, partitionAssignmentsByChannel);

      assignmentManager.initializeAssignment(subscriberId, subscriptionId, assignment);

      logger.info("Created initial assignments");
    } catch (Exception e) {
      logger.error("Creation of initial assignments failed", e);
      throw new RuntimeException(e);
    }
  }

  /**
   * 选主回调
   * <P>leader负责分组成员的管理，主要是给各个成员做统一的分配
   */
  private void onLeaderSelected(LeadershipController leadershipController) {
    logger.info("Calling onLeaderSelected");
    leaderSelected.run(leadershipController);
    partitionManager = new PartitionManager(partitionCount);
    previousGroupMembers = new HashSet<>();
    memberGroupManager = memberGroupManagerFactory.create(subscriberId, subscriptionId, Coordinator.this::onGroupMembersUpdated);
    logger.info("Called onLeaderSelected");
  }

  /**
   * 失去主地位后的回调
   */
  private void onLeaderRemoved() {
    logger.info("Calling memberGroupManager.stop(), subscriberId : {}, subscriptionId : {}", subscriberId, subscriptionId);
    memberGroupManager.stop();
    logger.info("Called memberGroupManager.stop(), subscriberId : {}, subscriptionId : {}", subscriberId, subscriptionId);

    logger.info("Calling leaderRemoved, subscriberId : {}, subscriptionId : {}", subscriberId, subscriptionId);
    leaderRemoved.run();
    logger.info("Called leaderRemoved, subscriberId : {}, subscriptionId : {}", subscriberId, subscriptionId);
  }

  private void onGroupMembersUpdated(Set<String> expectedGroupMembers) {
    logger.info("Updating group members, expectedGroupMembers : {}, subscriberId : {}, subscriptionId : {}", expectedGroupMembers, subscriberId, subscriptionId);

    try {
      if (!partitionManager.isInitialized()) {
        initializePartitionManager(expectedGroupMembers);
      } else {
        rebalance(expectedGroupMembers);
      }
    } catch (Exception e) {
      logger.error(e.getMessage(), e);
      return;
    }

    previousGroupMembers = expectedGroupMembers;
    logger.info("Updated group members, subscriberId : {}, subscriptionId : {}", subscriberId, subscriptionId);
  }

  private void initializePartitionManager(Set<String> expectedGroupMembers) {
    logger.info("Initializing partition manager, expectedGroupMembers : {}, subscriberId : {}, subscriptionId : {}", expectedGroupMembers, subscriberId, subscriptionId);
    Map<String, Assignment> assignments = expectedGroupMembers
            .stream()
            .collect(Collectors.toMap(Function.identity(), this::readAssignment));

    partitionManager
            .initialize(assignments)
            .forEach(this::saveAssignment);
  }

  private void rebalance(Set<String> expectedGroupMembers) {
    logger.info("Preparing to rebalance, expectedGroupMembers : {}, subscriberId : {}, subscriptionId : {}", expectedGroupMembers, subscriberId, subscriptionId);
    // 需移除的分组成员
    // 之前的分组成员(previousGroupMembers)如果没有包含在当前的待更新的分组成员(expectedGroupMembers)里面，则认为是需要移除的
    Set<String> removedGroupMembers = previousGroupMembers
            .stream()
            .filter(groupMember -> !expectedGroupMembers.contains(groupMember))
            .collect(Collectors.toSet());
    // 需新增的分组成员
    // 待更新的分组成员(expectedGroupMembers)没有在之前分组成员(previousGroupMembers)里面，则认为是需要新增的
    Map<String, Set<String>> addedGroupMembersWithTheirSubscribedChannels = expectedGroupMembers
            .stream()
            .filter(groupMember -> !previousGroupMembers.contains(groupMember))
            .collect(Collectors.toMap(Function.identity(), groupMember -> readAssignment(subscriptionId).getChannels()));
    // 重新分配，以及保存分配结果
    partitionManager
            .rebalance(addedGroupMembersWithTheirSubscribedChannels, removedGroupMembers)
            .forEach(this::saveAssignment);
  }

  private Assignment readAssignment(String groupMemberId) {
    return assignmentManager.readAssignment(subscriberId, groupMemberId);
  }

  /**
   * 把Assignment存下来
   */
  private void saveAssignment(String groupMemberId, Assignment assignment) {
    assignmentManager.saveAssignment(subscriberId, groupMemberId, assignment);
  }

  public void close() {
    assignmentListener.remove();
    groupMember.remove();
    leaderSelector.stop();
  }
}
