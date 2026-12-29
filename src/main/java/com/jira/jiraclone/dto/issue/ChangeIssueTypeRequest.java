package com.jira.jiraclone.dto.issue;

import com.jira.jiraclone.entity.IssueType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeIssueTypeRequest {

    @NotNull(message = "Issue type is required")
    private IssueType type;
}