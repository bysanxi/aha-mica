package com.kitaha.mica.messaging.kafka.consumer;

import org.apache.kafka.common.TopicPartition;

public interface TopicPartitionToSwimlaneMapping {
    Integer toSwimlane(TopicPartition topicPartition, String messageKey);
}
