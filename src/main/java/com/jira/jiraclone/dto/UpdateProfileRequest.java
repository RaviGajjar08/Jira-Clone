package com.jira.jiraclone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {

    @NotBlank(message = "Name is required")
    @Size(
            min = 3,
            max = 100,
            message = "Name must be between 3 and 100 characters"
    )
    private String name;
}