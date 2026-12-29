package com.jira.jiraclone.dto;


import com.jira.jiraclone.entity.WorkspaceRole;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateWorkspaceMemberRoleRequest {

    @NotNull
    private WorkspaceRole role;
}
