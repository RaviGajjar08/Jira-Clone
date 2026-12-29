package com.jira.jiraclone.dto;

import com.jira.jiraclone.entity.IssuePriority;
import com.jira.jiraclone.entity.IssueType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateIssueRequest {
    @NotBlank
    @Size(min =2,max = 255)
    private String title;

    @Size(max = 1000)
    private String description;

    private IssueType type;

    private IssuePriority priority;

    private LocalDate dueDate;
}
