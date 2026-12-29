package com.jira.jiraclone.mapper;

import com.jira.jiraclone.dto.WorkspaceResponse;
import com.jira.jiraclone.entity.Workspace;
import com.jira.jiraclone.entity.WorkspaceRole;
import org.springframework.stereotype.Component;

@Component
public class WorkspaceMapper {

    public WorkspaceResponse toResponse(
            Workspace workspace,
            WorkspaceRole currentUserRole
    ) {

        return WorkspaceResponse.builder()
                .id(workspace.getId())
                .name(workspace.getName())
                .description(
                        workspace.getDescription()
                )
                .logoUrl(
                        workspace.getLogoUrl()
                )
                .createdBy(
                        workspace.getCreatedBy()
                )
                .currentUserRole(
                        currentUserRole
                )
                .build();
    }
}