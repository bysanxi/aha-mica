package cool.et.messaging.common.partitionmanagement;

public interface GroupMemberFactory {
  GroupMember create(String groupId, String memberId);
}
