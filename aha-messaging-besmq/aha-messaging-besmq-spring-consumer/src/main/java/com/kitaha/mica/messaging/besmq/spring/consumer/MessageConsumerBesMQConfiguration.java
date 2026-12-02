package com.kitaha.mica.messaging.besmq.spring.consumer;

import com.kitaha.mica.event.coordination.leadership.LeaderSelectorFactory;
import com.kitaha.mica.event.coordination.leadership.zookeeper.ZkLeaderSelector;
import com.kitaha.mica.messaging.common.partitionmanagement.*;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(EventuateBesMQConsumerConfigurationPropertiesConfiguration.class)
public class MessageConsumerBesMQConfiguration {

    @Bean
    public MessageConsumerBesMQImpl messageConsumerBesMQ(EventuateBesMQConsumerConfigurationProperties properties,
                                                               CoordinatorFactory coordinatorFactory) {
        return new MessageConsumerBesMQImpl(coordinatorFactory,
//                properties.getBrokerAddresses(),
                properties.getPartitionCount(),
                properties.getUsername(),
                properties.getPassword());
    }

    @Bean
    public CoordinatorFactory coordinatorFactory(EventuateBesMQConsumerConfigurationProperties properties,
                                                 AssignmentManager assignmentManager,
                                                 AssignmentListenerFactory assignmentListenerFactory,
                                                 MemberGroupManagerFactory memberGroupManagerFactory,
                                                 LeaderSelectorFactory leaderSelectorFactory,
                                                 GroupMemberFactory groupMemberFactory) {
        return new CoordinatorFactoryImpl(assignmentManager,
                assignmentListenerFactory,
                memberGroupManagerFactory,
                leaderSelectorFactory,
                groupMemberFactory,
                properties.getPartitionCount());
    }

    @Bean
    public GroupMemberFactory groupMemberFactory(CuratorFramework curatorFramework) {
        return (groupId, memberId) -> new ZkGroupMember(curatorFramework, groupId, memberId);
    }

    @Bean
    public LeaderSelectorFactory leaderSelectorFactory(CuratorFramework curatorFramework) {
        return (lockId, leaderId, leaderSelectedCallback, leaderRemovedCallback) ->
                new ZkLeaderSelector(curatorFramework, lockId, leaderId, leaderSelectedCallback, leaderRemovedCallback);
    }

    @Bean
    public MemberGroupManagerFactory memberGroupManagerFactory(CuratorFramework curatorFramework) {
        return (groupId, memberId, groupMembersUpdatedCallback) ->
                new ZkMemberGroupManager(curatorFramework, groupId, memberId, groupMembersUpdatedCallback);
    }

    @Bean
    public AssignmentListenerFactory assignmentListenerFactory(CuratorFramework curatorFramework) {
        return (groupId, memberId, assignmentUpdatedCallback) ->
                new ZkAssignmentListener(curatorFramework, groupId, memberId, assignmentUpdatedCallback);
    }

    @Bean
    public AssignmentManager assignmentManager(CuratorFramework curatorFramework) {
        return new ZkAssignmentManager(curatorFramework);
    }

    @Bean
    public CuratorFramework curatorFramework(EventuateBesMQConsumerConfigurationProperties properties) {
        CuratorFramework framework = CuratorFrameworkFactory.newClient(properties.getZkUrl(),
                new ExponentialBackoffRetry(1000, 5));
        framework.start();
        return framework;
    }
}
