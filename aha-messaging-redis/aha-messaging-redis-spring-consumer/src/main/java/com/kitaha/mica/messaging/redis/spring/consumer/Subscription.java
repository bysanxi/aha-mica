package com.kitaha.mica.messaging.redis.spring.consumer;

import com.kitaha.mica.messaging.common.partitionmanagement.*;
import com.kitaha.mica.messaging.redis.spring.common.RedisUtil;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class Subscription {
  private final Logger logger = LoggerFactory.getLogger(getClass());

  private final String subscriptionId;
  private final String consumerId;
  private final RedisTemplate<String, String> redisTemplate;
  private final String subscriberId;
  private final RedisMessageHandler handler;
  private final long timeInMillisecondsToSleepWhenKeyDoesNotExist;
  private final long blockStreamTimeInMilliseconds;
  private ExecutorService executorService = Executors.newCachedThreadPool();
  private final Coordinator coordinator;
  private final Map<String, Set<Integer>> currentPartitionsByChannel = new HashMap<>();
  private final ConcurrentHashMap<ChannelPartition, ChannelProcessor> channelProcessorsByChannelAndPartition = new ConcurrentHashMap<>();
  private Optional<SubscriptionLifecycleHook> subscriptionLifecycleHook = Optional.empty();
  private Optional<SubscriptionLeaderHook> leaderHook = Optional.empty();
  private Optional<Runnable> closingCallback = Optional.empty();

  public Subscription(String subscriptionId,
                      String consumerId,
                      RedisTemplate<String, String> redisTemplate,
                      String subscriberId,
                      Set<String> channels,
                      RedisMessageHandler handler,
                      CoordinatorFactory coordinatorFactory,
                      long timeInMillisecondsToSleepWhenKeyDoesNotExist,
                      long blockStreamTimeInMilliseconds) {

    this.subscriptionId = subscriptionId;
    this.consumerId = consumerId;
    this.redisTemplate = redisTemplate;
    this.subscriberId = subscriberId;
    this.handler = handler;
    this.timeInMillisecondsToSleepWhenKeyDoesNotExist = timeInMillisecondsToSleepWhenKeyDoesNotExist;
    this.blockStreamTimeInMilliseconds = blockStreamTimeInMilliseconds;

    channels.forEach(channelName -> currentPartitionsByChannel.put(channelName, new HashSet<>()));

    coordinator = coordinatorFactory.makeCoordinator(subscriberId,
            channels,
            subscriptionId,
            this::assignmentUpdated,
            RedisKeyUtil.keyForLeaderLock(subscriberId),
            (leadershipController) -> leaderHook.ifPresent(hook -> hook.leaderUpdated(true, subscriptionId)),
            () -> leaderHook.ifPresent(hook -> hook.leaderUpdated(false, subscriptionId)));

    logger.info("subscription created (channels = {}, {})", channels, identificationInformation());
  }

  public void setSubscriptionLifecycleHook(SubscriptionLifecycleHook subscriptionLifecycleHook) {
    this.subscriptionLifecycleHook = Optional.ofNullable(subscriptionLifecycleHook);
  }

  public void setLeaderHook(SubscriptionLeaderHook leaderHook) {
    this.leaderHook = Optional.ofNullable(leaderHook);
  }

  public void setClosingCallback(Runnable closingCallback) {
    this.closingCallback = Optional.of(closingCallback);
  }

  /**
   * 分配改变的时候的回调
   * @param assignment
   */
  private void assignmentUpdated(Assignment assignment) {

    logger.info("assignment is updated (assignment = {}, {})", assignment, identificationInformation());

    for (String channelName : currentPartitionsByChannel.keySet()) {
      Set<Integer> currentPartitions = currentPartitionsByChannel.get(channelName);
      Set<Integer> expectedPartitions = assignment.getPartitionAssignmentsByChannel().get(channelName);

      Set<Integer> resignedPartitions = currentPartitions
              .stream()
              .filter(currentPartition -> !expectedPartitions.contains(currentPartition))
              .collect(Collectors.toSet());

      logger.info("partitions resigned (resigned partitions = {}, {})", resignedPartitions, identificationInformation());

      Set<Integer> assignedPartitions = expectedPartitions
              .stream()
              .filter(expectedPartition -> !currentPartitions.contains(expectedPartition))
              .collect(Collectors.toSet());

      logger.info("partitions asigned (resigned partitions = {}, {})", assignment, identificationInformation());

      // 把之前的消息处理线程停掉
      resignedPartitions.forEach(resignedPartition ->
        channelProcessorsByChannelAndPartition.remove(new ChannelPartition(channelName, resignedPartition)).stop());

      // 开启消息处理线程
      assignedPartitions.forEach(assignedPartition -> {
        ChannelProcessor channelProcessor = new ChannelProcessor(redisTemplate,
                subscriberId,
                RedisUtil.channelToRedisStream(channelName, assignedPartition),
                handler,
                identificationInformation(),
                timeInMillisecondsToSleepWhenKeyDoesNotExist,
                blockStreamTimeInMilliseconds);

        executorService.submit(channelProcessor::process);

        channelProcessorsByChannelAndPartition.put(new ChannelPartition(channelName, assignedPartition), channelProcessor);
      });

      /*
      for (Integer assignedPartition : assignedPartitions) {
        ChannelProcessor channelProcessor = new ChannelProcessor(redisTemplate,
                subscriberId,
                RedisUtil.channelToRedisStream(channelName, assignedPartition),
                handler,
                identificationInformation(),
                timeInMillisecondsToSleepWhenKeyDoesNotExist,
                blockStreamTimeInMilliseconds);


        // 1. 线程池工厂
        ThreadFactory factory = (Runnable r) -> {
          //创建一个线程
          Thread t = new Thread(r);
          //给创建的线程设置UncaughtExceptionHandler对象 里面实现异常的默认逻辑
          t.setUncaughtExceptionHandler((Thread thread1, Throwable e) -> {
            System.out.println("线程工厂设置的exceptionHandler" + e.getMessage());
          });
          return t;
        };

        // 2. 创建自己定义线程池
        if (executorService == null) {
          executorService = new ThreadPoolExecutor(
                  1,
                  1,
                  0,
                  TimeUnit.MILLISECONDS,
                  new LinkedBlockingQueue<>(10),
                  factory);
        }

        executorService.execute(channelProcessor::process);

        channelProcessorsByChannelAndPartition.put(new ChannelPartition(channelName, assignedPartition), channelProcessor);
      }
      */

      currentPartitionsByChannel.put(channelName, expectedPartitions);

      subscriptionLifecycleHook.ifPresent(sh -> sh.partitionsUpdated(channelName, subscriptionId, expectedPartitions));
    }
  }

  public void close() {
    coordinator.close();
    channelProcessorsByChannelAndPartition.values().forEach(ChannelProcessor::stop);
  }

  private String identificationInformation() {
    return String.format("(consumerId = %s, subscriptionId = %s, subscriberId = %s)", consumerId, subscriptionId, subscriberId);
  }

  private static class ChannelPartition {
    private String channel;
    private int partition;

    public ChannelPartition() {
    }

    public ChannelPartition(String channel, int partition) {
      this.channel = channel;
      this.partition = partition;
    }

    public String getChannel() {
      return channel;
    }

    public void setChannel(String channel) {
      this.channel = channel;
    }

    public int getPartition() {
      return partition;
    }

    public void setPartition(int partition) {
      this.partition = partition;
    }

    @Override
    public int hashCode() {
      return HashCodeBuilder.reflectionHashCode(this);
    }

    @Override
    public boolean equals(Object obj) {
      return EqualsBuilder.reflectionEquals(this, obj);
    }
  }
}
