package com.jira.jiraclone.dto.issue;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IssueSubtaskCountResponse {

    private Long issueId;

    private String issueKey;

    private long totalSubtasks;

    private long completedSubtasks;
}