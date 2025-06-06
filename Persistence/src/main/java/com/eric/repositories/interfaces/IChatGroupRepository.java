package com.eric.repositories.interfaces;

import com.eric.ChatGroup;
import com.eric.User;
import java.util.List;

public interface IChatGroupRepository extends IRepository<Long, ChatGroup> {
    List<ChatGroup> findByCreatedBy(User creator);
    List<ChatGroup> findByNameContaining(String name);
    List<ChatGroup> findActiveGroups();
    List<ChatGroup> findGroupsByMember(User member);
}