package com.eric.controllers;

import com.eric.services.interfaces.IChatGroupService;
import com.eric.dto.ChatGroupDTO;
import com.eric.dto.GroupMemberDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/groups")
@CrossOrigin(origins = "*")
public class ChatGroupController {

    @Autowired
    private IChatGroupService chatGroupService;

    @PostMapping
    public ResponseEntity<ChatGroupDTO> createGroup(@Valid @RequestBody ChatGroupDTO groupDTO) {
        try {
            ChatGroupDTO group = chatGroupService.createGroup(groupDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(group);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChatGroupDTO> getGroupById(@PathVariable Long id) {
        Optional<ChatGroupDTO> group = chatGroupService.getGroupById(id);
        return group.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/creator/{creatorId}")
    public ResponseEntity<List<ChatGroupDTO>> getGroupsByCreator(@PathVariable Long creatorId) {
        List<ChatGroupDTO> groups = chatGroupService.getGroupsByCreator(creatorId);
        return ResponseEntity.ok(groups);
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<ChatGroupDTO>> getGroupsByMember(@PathVariable Long memberId) {
        List<ChatGroupDTO> groups = chatGroupService.getGroupsByMember(memberId);
        return ResponseEntity.ok(groups);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ChatGroupDTO>> searchGroups(@RequestParam String name) {
        List<ChatGroupDTO> groups = chatGroupService.searchGroups(name);
        return ResponseEntity.ok(groups);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChatGroupDTO> updateGroup(@PathVariable Long id, @Valid @RequestBody ChatGroupDTO groupDTO) {
        try {
            ChatGroupDTO group = chatGroupService.updateGroup(id, groupDTO);
            return ResponseEntity.ok(group);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroup(@PathVariable Long id) {
        chatGroupService.deleteGroup(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{groupId}/members")
    public ResponseEntity<GroupMemberDTO> addMember(@PathVariable Long groupId, @RequestParam Long userId) {
        try {
            GroupMemberDTO member = chatGroupService.addMember(groupId, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(member);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{groupId}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long groupId, @PathVariable Long userId) {
        chatGroupService.removeMember(groupId, userId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{groupId}/members/{userId}/role")
    public ResponseEntity<Void> updateMemberRole(
            @PathVariable Long groupId,
            @PathVariable Long userId,
            @RequestParam String role) {
        chatGroupService.updateMemberRole(groupId, userId, role);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{groupId}/members")
    public ResponseEntity<List<GroupMemberDTO>> getGroupMembers(@PathVariable Long groupId) {
        List<GroupMemberDTO> members = chatGroupService.getGroupMembers(groupId);
        return ResponseEntity.ok(members);
    }

    @GetMapping("/{groupId}/members/{userId}/check")
    public ResponseEntity<Boolean> isUserInGroup(@PathVariable Long groupId, @PathVariable Long userId) {
        boolean isInGroup = chatGroupService.isUserInGroup(userId, groupId);
        return ResponseEntity.ok(isInGroup);
    }
}