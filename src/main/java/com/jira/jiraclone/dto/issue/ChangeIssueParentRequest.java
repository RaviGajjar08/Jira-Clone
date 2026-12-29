package com.jira.jiraclone.dto.issue;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeIssueParentRequest {

    @NotNull(message = "Parent issue ID is required")
    private Long parentIssueId;
}
