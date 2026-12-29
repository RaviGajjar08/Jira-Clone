package com.jira.jiraclone.dto;

import com.jira.jiraclone.entity.ProjectStatus;
import com.jira.jiraclone.entity.ProjectVisibility;
import lombok.Data;

@Data
public class ProjectSearchRequest {

    private String keyword;

    private Long workspaceId;

    private ProjectVisibility visibility;

    private ProjectStatus status;
}
