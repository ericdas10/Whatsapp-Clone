package com.eric.repositories.interfaces;

import com.eric.GroupMember;
import com.eric.ChatGroup;
import com.eric.User;
import com.eric.GroupRole;
import java.util.List;
import java.util.Optional;

public interface IGroupMemberRepository extends IRepository<Long, GroupMember> {
    Optional<GroupMember> findByGroupAndUser(ChatGroup group, User user);
    List<GroupMember> findByGroup(ChatGroup group);
    List<GroupMember> findByUser(User user);
    List<GroupMember> findByGroupAndRole(ChatGroup group, GroupRole role);
    List<GroupMember> findActiveByGroup(ChatGroup group);
    boolean isUserInGroup(User user, ChatGroup group);
    int countActiveMembers(ChatGroup group);
}