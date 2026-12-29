package com.jira.jiraclone.dto.issue;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IssueProgressResponse {

    private Long issueId;

    private String issueKey;

    private String issueType;

    private long totalChildren;

    private long completedChildren;

    private double progressPercentage;
}