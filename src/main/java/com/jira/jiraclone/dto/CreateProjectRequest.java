package com.jira.jiraclone.dto;


import com.jira.jiraclone.entity.ProjectVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateProjectRequest {

    @NotBlank
    @Size(min = 2, max = 150)
    private String name;

    @NotBlank
    @Size(min = 2, max = 10)
    @Pattern(
            regexp = "^[A-Za-z][A-Za-z0-9]*$",
            message =
                    "Project key must start with a letter and contain only letters and numbers"
    )
    private String key;

    @Size(max = 2000)
    private String description;

    @NotNull
    private ProjectVisibility visibility;
}