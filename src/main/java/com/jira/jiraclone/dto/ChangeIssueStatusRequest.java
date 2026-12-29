package com.jira.jiraclone.dto;


import com.jira.jiraclone.entity.IssueStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeIssueStatusRequest {

    @NotNull
    private IssueStatus status;
}