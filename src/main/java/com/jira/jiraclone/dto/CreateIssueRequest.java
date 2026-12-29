package com.jira.jiraclone.dto;



import com.jira.jiraclone.entity.IssuePriority;
import com.jira.jiraclone.entity.IssueType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateIssueRequest {

    @NotBlank
    @Size(
            min = 2,
            max = 200
    )
    private String title;

    @Size(max = 10000)
    private String description;

    @NotNull
    private IssueType type;

    @NotNull
    private IssuePriority priority;

    private LocalDate dueDate;

    private Long assigneeId;

    private Long parentIssueId;
}
