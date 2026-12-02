package com.kitaha.mica.messaging.besmq.spring.consumer;

import java.nio.charset.StandardCharsets;

public class ZkUtil {
  public static String pathForAssignment(String groupId, String memberId) {
    return String.format("/eventuate-tram/besmq/consumer-assignments/%s/%s", groupId, memberId);
  }

  public static String pathForMemberGroup(String groupId) {
    return String.format("/eventuate-tram/besmq/consumer-groups/%s", groupId);
  }

  public static String pathForGroupMember(String groupId, String memberId) {
    return String.format("/eventuate-tram/besmq/consumer-groups/%s/%s", groupId, memberId);
  }

  public static String pathForLeader(String groupId) {
    return String.format("/eventuate-tram/besmq/consumer-leaders/%s", groupId);
  }

  public static String byteArrayToString(byte[] bytes) {
    return new String(bytes, StandardCharsets.UTF_8);
  }

  public static byte[] stringToByteArray(String string) {
    return string.getBytes(StandardCharsets.UTF_8);
  }
}
