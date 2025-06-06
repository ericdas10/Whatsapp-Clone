package com.eric.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public class ChatGroupDTO {
    private Long id;

    @NotBlank(message = "Group name is required")
    @Size(min = 1, max = 100, message = "Group name must be between 1 and 100 characters")
    private String name;

    private String description;
    private String groupPictureUrl;

    @NotNull(message = "Creator ID is required")
    private Long createdById;
    private String createdByUsername;

    private LocalDateTime createdAt;
    private Boolean isActive = true;
    private Integer memberCount;
    private List<GroupMemberDTO> members;

    // Constructors
    public ChatGroupDTO() {}

    public ChatGroupDTO(String name, Long createdById) {
        this.name = name;
        this.createdById = createdById;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGroupPictureUrl() { return groupPictureUrl; }
    public void setGroupPictureUrl(String groupPictureUrl) { this.groupPictureUrl = groupPictureUrl; }

    public Long getCreatedById() { return createdById; }
    public void setCreatedById(Long createdById) { this.createdById = createdById; }

    public String getCreatedByUsername() { return createdByUsername; }
    public void setCreatedByUsername(String createdByUsername) { this.createdByUsername = createdByUsername; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Integer getMemberCount() { return memberCount; }
    public void setMemberCount(Integer memberCount) { this.memberCount = memberCount; }

    public List<GroupMemberDTO> getMembers() { return members; }
    public void setMembers(List<GroupMemberDTO> members) { this.members = members; }
}