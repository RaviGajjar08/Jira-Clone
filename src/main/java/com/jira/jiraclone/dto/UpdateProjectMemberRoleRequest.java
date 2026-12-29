package com.jira.jiraclone.dto;


import com.jira.jiraclone.entity.ProjectRole;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateProjectMemberRoleRequest {

    @NotNull
    private ProjectRole role;
}
