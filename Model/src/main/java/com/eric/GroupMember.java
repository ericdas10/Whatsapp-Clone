package com.eric;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@jakarta.persistence.Entity
@Table(name = "group_members")
public class GroupMember extends Entity<Long> implements Serializable {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private ChatGroup group;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private GroupRole role;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    public GroupMember() {
        this.joinedAt = LocalDateTime.now();
        this.role = GroupRole.MEMBER;
    }

    public GroupMember(ChatGroup group, User user) {
        this();
        this.group = group;
        this.user = user;
    }

    public GroupMember(ChatGroup group, User user, GroupRole role) {
        this(group, user);
        this.role = role;
    }

    // Getters and Setters
    public ChatGroup getGroup() { return group; }
    public void setGroup(ChatGroup group) { this.group = group; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public GroupRole getRole() { return role; }
    public void setRole(GroupRole role) { this.role = role; }

    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    @Override
    public String toString() {
        return "GroupMember{" +
                "id=" + getId() +
                ", group=" + group.getName() +
                ", user=" + user.getUsername() +
                ", role=" + role +
                ", joinedAt=" + joinedAt +
                ", isActive=" + isActive +
                '}';
    }
}