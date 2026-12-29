package com.jira.jiraclone.dto;


import com.jira.jiraclone.entity.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
public class IssueResponse {

    private Long id;

    private String issueKey;

    private String title;

    private String description;

    private IssueType type;

    private IssuePriority priority;

    private IssueStatus status;

    private LocalDate dueDate;

    private Long assigneeId;

    private String assigneeName;

    private Long reporterId;

    private String reporterName;

    private Long projectId;

    private String projectKey;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Long parentIssueId;

    private String parentIssueKey;

    private Set<String> labels;
}
