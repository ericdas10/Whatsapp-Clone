package com.eric.services.impl;

import com.eric.services.interfaces.IChatGroupService;
import com.eric.dto.ChatGroupDTO;
import com.eric.dto.GroupMemberDTO;
import com.eric.ChatGroup;
import com.eric.GroupMember;
import com.eric.GroupRole;
import com.eric.User;
import com.eric.repositories.interfaces.IChatGroupRepository;
import com.eric.repositories.interfaces.IGroupMemberRepository;
import com.eric.repositories.interfaces.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChatGroupService implements IChatGroupService {

    @Autowired
    private IChatGroupRepository chatGroupRepository;

    @Autowired
    private IGroupMemberRepository groupMemberRepository;

    @Autowired
    private IUserRepository userRepository;

    @Override
    public ChatGroupDTO createGroup(ChatGroupDTO groupDTO) {
        Optional<User> creator = userRepository.findOne(groupDTO.getCreatedById());
        if (creator.isEmpty()) {
            throw new RuntimeException("Creator not found");
        }

        ChatGroup group = new ChatGroup(groupDTO.getName(), creator.get());
        group.setDescription(groupDTO.getDescription());
        group.setGroupPictureUrl(groupDTO.getGroupPictureUrl());

        Optional<ChatGroup> savedGroup = chatGroupRepository.save(group);
        if (savedGroup.isPresent()) {
            // Add creator as admin member
            GroupMember adminMember = new GroupMember(savedGroup.get(), creator.get(), GroupRole.ADMIN);
            groupMemberRepository.save(adminMember);

            return convertToDTO(savedGroup.get());
        }
        throw new RuntimeException("Failed to create group");
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChatGroupDTO> getGroupById(Long id) {
        return chatGroupRepository.findOne(id).map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatGroupDTO> getGroupsByCreator(Long creatorId) {
        Optional<User> creator = userRepository.findOne(creatorId);
        if (creator.isEmpty()) {
            throw new RuntimeException("Creator not found");
        }

        return chatGroupRepository.findByCreatedBy(creator.get())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatGroupDTO> getGroupsByMember(Long memberId) {
        Optional<User> member = userRepository.findOne(memberId);
        if (member.isEmpty()) {
            throw new RuntimeException("Member not found");
        }

        return chatGroupRepository.findGroupsByMember(member.get())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatGroupDTO> searchGroups(String name) {
        return chatGroupRepository.findByNameContaining(name)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ChatGroupDTO updateGroup(Long id, ChatGroupDTO groupDTO) {
        Optional<ChatGroup> existingGroup = chatGroupRepository.findOne(id);
        if (existingGroup.isPresent()) {
            ChatGroup group = existingGroup.get();
            if (groupDTO.getName() != null) group.setName(groupDTO.getName());
            if (groupDTO.getDescription() != null) group.setDescription(groupDTO.getDescription());
            if (groupDTO.getGroupPictureUrl() != null) group.setGroupPictureUrl(groupDTO.getGroupPictureUrl());

            Optional<ChatGroup> updatedGroup = chatGroupRepository.update(id, group);
            if (updatedGroup.isPresent()) {
                return convertToDTO(updatedGroup.get());
            }
        }
        throw new RuntimeException("Group not found");
    }

    @Override
    public void deleteGroup(Long id) {
        Optional<ChatGroup> group = chatGroupRepository.findOne(id);
        if (group.isPresent()) {
            ChatGroup g = group.get();
            g.setIsActive(false);
            chatGroupRepository.update(id, g);
        }
    }

    @Override
    public GroupMemberDTO addMember(Long groupId, Long userId) {
        Optional<ChatGroup> group = chatGroupRepository.findOne(groupId);
        Optional<User> user = userRepository.findOne(userId);

        if (group.isEmpty() || user.isEmpty()) {
            throw new RuntimeException("Group or user not found");
        }

        // Check if user is already in group
        if (groupMemberRepository.isUserInGroup(user.get(), group.get())) {
            throw new RuntimeException("User is already in the group");
        }

        GroupMember member = new GroupMember(group.get(), user.get());
        Optional<GroupMember> savedMember = groupMemberRepository.save(member);

        if (savedMember.isPresent()) {
            return convertMemberToDTO(savedMember.get());
        }
        throw new RuntimeException("Failed to add member");
    }

    @Override
    public void removeMember(Long groupId, Long userId) {
        Optional<ChatGroup> group = chatGroupRepository.findOne(groupId);
        Optional<User> user = userRepository.findOne(userId);

        if (group.isEmpty() || user.isEmpty()) {
            throw new RuntimeException("Group or user not found");
        }

        Optional<GroupMember> member = groupMemberRepository.findByGroupAndUser(group.get(), user.get());
        if (member.isPresent()) {
            GroupMember m = member.get();
            m.setIsActive(false);
            groupMemberRepository.update(m.getId(), m);
        }
    }

    @Override
    public void updateMemberRole(Long groupId, Long userId, String role) {
        Optional<ChatGroup> group = chatGroupRepository.findOne(groupId);
        Optional<User> user = userRepository.findOne(userId);

        if (group.isEmpty() || user.isEmpty()) {
            throw new RuntimeException("Group or user not found");
        }

        Optional<GroupMember> member = groupMemberRepository.findByGroupAndUser(group.get(), user.get());
        if (member.isPresent()) {
            GroupMember m = member.get();
            m.setRole(GroupRole.valueOf(role.toUpperCase()));
            groupMemberRepository.update(m.getId(), m);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupMemberDTO> getGroupMembers(Long groupId) {
        Optional<ChatGroup> group = chatGroupRepository.findOne(groupId);
        if (group.isEmpty()) {
            throw new RuntimeException("Group not found");
        }

        return groupMemberRepository.findActiveByGroup(group.get())
                .stream()
                .map(this::convertMemberToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUserInGroup(Long userId, Long groupId) {
        Optional<ChatGroup> group = chatGroupRepository.findOne(groupId);
        Optional<User> user = userRepository.findOne(userId);

        if (group.isEmpty() || user.isEmpty()) {
            return false;
        }

        return groupMemberRepository.isUserInGroup(user.get(), group.get());
    }

    private ChatGroupDTO convertToDTO(ChatGroup group) {
        ChatGroupDTO dto = new ChatGroupDTO();
        dto.setId(group.getId());
        dto.setName(group.getName());
        dto.setDescription(group.getDescription());
        dto.setGroupPictureUrl(group.getGroupPictureUrl());
        dto.setCreatedById(group.getCreatedBy().getId());
        dto.setCreatedByUsername(group.getCreatedBy().getUsername());
        dto.setCreatedAt(group.getCreatedAt());
        dto.setIsActive(group.getIsActive());
        dto.setMemberCount(groupMemberRepository.countActiveMembers(group));
        return dto;
    }

    private GroupMemberDTO convertMemberToDTO(GroupMember member) {
        GroupMemberDTO dto = new GroupMemberDTO();
        dto.setId(member.getId());
        dto.setGroupId(member.getGroup().getId());
        dto.setGroupName(member.getGroup().getName());
        dto.setUserId(member.getUser().getId());
        dto.setUsername(member.getUser().getUsername());
        dto.setRole(member.getRole());
        dto.setJoinedAt(member.getJoinedAt());
        dto.setIsActive(member.getIsActive());
        return dto;
    }
}