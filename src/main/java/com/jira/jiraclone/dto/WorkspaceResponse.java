package com.jira.jiraclone.dto;

import com.jira.jiraclone.entity.WorkspaceRole;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WorkspaceResponse {

    private Long id;

    private String name;

    private String description;

    private String logoUrl;

    private String createdBy;

    /*
     * Role of the currently authenticated user
     * inside this workspace.
     *
     * OWNER
     * ADMIN
     * MEMBER
     */
    private WorkspaceRole currentUserRole;
}