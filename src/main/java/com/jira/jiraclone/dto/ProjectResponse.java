package com.jira.jiraclone.dto;



import com.jira.jiraclone.entity.ProjectRole;
import com.jira.jiraclone.entity.ProjectVisibility;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ProjectResponse {

    private Long id;

    private String name;

    private String key;

    private String description;

    private String iconUrl;

    private ProjectVisibility visibility;

    private Long workspaceId;

    private String workspaceName;

    private ProjectRole currentUserRole;

    private String createdBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
