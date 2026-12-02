package com.kitaha.mica.event.coordination.leadership.zookeeper;

import com.kitaha.mica.event.coordination.leadership.EventuateLeaderSelector;
import com.kitaha.mica.event.coordination.leadership.LeaderSelectedCallback;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.recipes.leader.CancelLeadershipException;
import org.apache.curator.framework.recipes.leader.LeaderSelector;
import org.apache.curator.framework.recipes.leader.LeaderSelectorListener;
import org.apache.curator.framework.state.ConnectionState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;

public class ZkLeaderSelector implements EventuateLeaderSelector {
    private Logger logger = LoggerFactory.getLogger(getClass());

    private CuratorFramework curatorFramework;
    private String lockId;
    private String leaderId;
    private LeaderSelectedCallback leaderSelectedCallback;
    private Runnable leaderRemovedCallback;
    private LeaderSelector leaderSelector;

    public ZkLeaderSelector(CuratorFramework curatorFramework,
                            String lockId,
                            LeaderSelectedCallback leaderSelectedCallback,
                            Runnable leaderRemovedCallback) {

        this(curatorFramework, lockId, UUID.randomUUID().toString(), leaderSelectedCallback, leaderRemovedCallback);
    }

    public ZkLeaderSelector(CuratorFramework curatorFramework,
                            String lockId,
                            String leaderId,
                            LeaderSelectedCallback leaderSelectedCallback,
                            Runnable leaderRemovedCallback) {
        this.curatorFramework = curatorFramework;
        this.lockId = lockId;
        this.leaderId = leaderId;
        this.leaderSelectedCallback = leaderSelectedCallback;
        this.leaderRemovedCallback = leaderRemovedCallback;
    }

    /**
     * 启动选择器
     * <P>1. 创建一个zk选择器，设置一个选举监听器给选择器；
     * <P>2. 启动zk选择器；
     * <P>   a. 被选举上了，调用监听器的takeLeadership；
     * <P>      * 启动选上的领导者；
     * <P>      * 等待领导者运行结束；
     */
    @Override
    public void start() {
        logger.info("Starting leader selector");

        leaderSelector = new LeaderSelector(curatorFramework, lockId, new LeaderSelectorListener() {
            @Override
            public void takeLeadership(CuratorFramework client) {
                CountDownLatch stopCountDownLatch = new CountDownLatch(1);

                try {
                    logger.info("Calling leaderSelectedCallback, leaderId : {}", leaderId);
                    leaderSelectedCallback.run(new ZkLeadershipController(stopCountDownLatch));
                    logger.info("Called leaderSelectedCallback, leaderId : {}", leaderId);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                    logger.info("Calling leaderRemovedCallback, leaderId : {}", leaderId);
                    leaderRemovedCallback.run();
                    logger.info("Called leaderRemovedCallback, leaderId : {}", leaderId);
                    return;
                }
                try {
                    stopCountDownLatch.await();
                } catch (InterruptedException e) {
                    logger.error("Leadership interrupted", e);
                }
                try {
                    logger.info("Calling leaderRemovedCallback, leaderId : {}", leaderId);
                    leaderRemovedCallback.run();
                    logger.info("Called leaderRemovedCallback, leaderId : {}", leaderId);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }

            @Override
            public void stateChanged(CuratorFramework client, ConnectionState newState) {
                logger.info("StateChanged, state : {}, leaderId : {}", newState, leaderId);
                if (newState == ConnectionState.SUSPENDED || newState == ConnectionState.LOST) {
                    throw new CancelLeadershipException();
                }
            }
        });

        // 设置当选择器释放了领导权的节点后，自动再次尝试获取领导权
        leaderSelector.autoRequeue();

        leaderSelector.start();

        logger.info("Started leader selector");
    }

    @Override
    public void stop() {
        logger.info("Closing leader selector, leaderId : {}", leaderId);
        leaderSelector.close();
        logger.info("Closed leader selector, leaderId : {}", leaderId);
    }
}

