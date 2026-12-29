package com.jira.jiraclone.dto;



import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ActivityLogResponse {

    private Long id;

    private String action;

    private String entityType;

    private Long entityId;

    private String performedBy;

    private String description;

    private LocalDateTime createdAt;
}
