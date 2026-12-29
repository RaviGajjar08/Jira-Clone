package com.jira.jiraclone.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;

@Data
public class UpdateIssueLabelsRequest {

    @NotNull
    private Set<String> labels;
}
