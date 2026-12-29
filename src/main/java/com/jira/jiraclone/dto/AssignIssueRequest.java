package com.jira.jiraclone.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignIssueRequest {

    @NotNull
    private Long userId;
}