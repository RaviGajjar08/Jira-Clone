package com.jira.jiraclone.dto;



import com.jira.jiraclone.entity.WorkspaceRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InviteWorkspaceMemberRequest {

    @NotBlank
    @Email
    private String email;

    @NotNull
    private WorkspaceRole role;
}
