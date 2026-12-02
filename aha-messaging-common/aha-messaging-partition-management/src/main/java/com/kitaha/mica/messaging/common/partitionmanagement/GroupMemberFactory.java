package com.kitaha.mica.messaging.common.partitionmanagement;

public interface GroupMemberFactory {
  GroupMember create(String groupId, String memberId);
}
