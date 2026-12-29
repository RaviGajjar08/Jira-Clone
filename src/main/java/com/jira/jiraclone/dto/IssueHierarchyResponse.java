package com.jira.jiraclone.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class IssueHierarchyResponse {

    private IssueResponse issue;

    private List<IssueResponse> children;
}
