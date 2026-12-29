package com.jira.jiraclone.dto;

import com.jira.jiraclone.entity.ProjectVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProjectRequest {

    @NotBlank
    @Size(min = 2, max = 150)
    private String name;

    @Size(max = 2000)
    private String description;

    @NotNull
    private ProjectVisibility visibility;
}
