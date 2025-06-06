package com.eric.dto;

import com.eric.GroupRole;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class GroupMemberDTO {
    private Long id;

    @NotNull(message = "Group ID is required")
    private Long groupId;
    private String groupName;

    @NotNull(message = "User ID is required")
    private Long userId;
    private String username;

    private GroupRole role = GroupRole.MEMBER;
    private LocalDateTime joinedAt;
    private Boolean isActive = true;

    // Constructors
    public GroupMemberDTO() {}

    public GroupMemberDTO(Long groupId, Long userId) {
        this.groupId = groupId;
        this.userId = userId;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getGroupId() { return groupId; }
    public void setGroupId(Long groupId) { this.groupId = groupId; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public GroupRole getRole() { return role; }
    public void setRole(GroupRole role) { this.role = role; }

    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
