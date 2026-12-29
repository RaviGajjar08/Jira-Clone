package com.jira.jiraclone.dto;


import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class IssueCommentResponse {

    private Long id;

    private String content;

    private Long authorId;

    private String authorName;

    private String authorAvatarUrl;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}