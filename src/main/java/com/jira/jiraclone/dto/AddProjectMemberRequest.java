package com.jira.jiraclone.dto;

import com.jira.jiraclone.entity.ProjectRole;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddProjectMemberRequest {

    @NotNull
    private Long userId;

    @NotNull
    private ProjectRole role;
}
