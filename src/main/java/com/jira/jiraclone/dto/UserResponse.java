package com.jira.jiraclone.dto;

import com.jira.jiraclone.entity.Role;
import com.jira.jiraclone.entity.UserStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserResponse {

    private Long id;

    private String name;

    private String email;

    private Role role;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime lastLoginAt;

    private String avatarUrl;

    private UserStatus status;

    private boolean enabled;

    private LocalDateTime lastActivityAt;
}