package com.jira.jiraclone.dto;


import com.jira.jiraclone.entity.UserStatus;
import com.jira.jiraclone.entity.WorkspaceRole;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class WorkspaceMemberResponse {

    private Long membershipId;

    private Long userId;

    private String name;

    private String email;

    private String avatarUrl;

    private UserStatus status;

    private WorkspaceRole role;

    private LocalDateTime joinedAt;
}
