package com.jira.jiraclone.mapper;



import com.jira.jiraclone.dto.ProjectResponse;
import com.jira.jiraclone.entity.Project;
import com.jira.jiraclone.entity.ProjectRole;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public ProjectResponse toResponse(
            Project project,
            ProjectRole currentUserRole
    ) {

        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .key(project.getKey())
                .description(project.getDescription())
                .iconUrl(project.getIconUrl())
                .visibility(project.getVisibility())
                .workspaceId(
                        project.getWorkspace().getId()
                )
                .workspaceName(
                        project.getWorkspace().getName()
                )
                .currentUserRole(currentUserRole)
                .createdBy(project.getCreatedBy())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();

    }
}
