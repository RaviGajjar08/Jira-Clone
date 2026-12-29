package com.jira.jiraclone.dto;



import com.jira.jiraclone.entity.ProjectRole;
import com.jira.jiraclone.entity.UserStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ProjectMemberResponse {

    private Long membershipId;

    private Long userId;

    private String name;

    private String email;

    private String avatarUrl;

    private UserStatus status;

    private ProjectRole role;

    private LocalDateTime joinedAt;
}
