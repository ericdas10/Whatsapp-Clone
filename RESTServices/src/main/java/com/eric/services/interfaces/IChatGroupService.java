package com.eric.services.interfaces;

import com.eric.dto.ChatGroupDTO;
import com.eric.dto.GroupMemberDTO;
import java.util.List;
import java.util.Optional;

public interface IChatGroupService {
    ChatGroupDTO createGroup(ChatGroupDTO groupDTO);
    Optional<ChatGroupDTO> getGroupById(Long id);
    List<ChatGroupDTO> getGroupsByCreator(Long creatorId);
    List<ChatGroupDTO> getGroupsByMember(Long memberId);
    List<ChatGroupDTO> searchGroups(String name);
    ChatGroupDTO updateGroup(Long id, ChatGroupDTO groupDTO);
    void deleteGroup(Long id);
    GroupMemberDTO addMember(Long groupId, Long userId);
    void removeMember(Long groupId, Long userId);
    void updateMemberRole(Long groupId, Long userId, String role);
    List<GroupMemberDTO> getGroupMembers(Long groupId);
    boolean isUserInGroup(Long userId, Long groupId);
}