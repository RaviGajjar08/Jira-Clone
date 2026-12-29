package com.jira.jiraclone.dto;


import com.jira.jiraclone.entity.InvitationStatus;
import com.jira.jiraclone.entity.WorkspaceRole;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class WorkspaceInvitationResponse {

    private Long id;

    private String email;

    private Long workspaceId;

    private String workspaceName;

    private WorkspaceRole role;

    private InvitationStatus status;

    private LocalDateTime expiryDate;

    private LocalDateTime createdAt;
}
