package com.jira.jiraclone.mapper;

import com.jira.jiraclone.dto.IssueResponse;
import com.jira.jiraclone.entity.Issue;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

@Component
public class IssueMapper {

    public IssueResponse toResponse(Issue issue) {

        return IssueResponse.builder()

                .id(issue.getId())

                .issueKey(issue.getIssueKey())

                .title(issue.getTitle())

                .description(issue.getDescription())

                .type(issue.getType())

                .priority(issue.getPriority())

                .status(issue.getStatus())

                .dueDate(issue.getDueDate())

                .labels(
                        issue.getLabels()
                                .stream()
                                .map(label -> label.getName())
                                .collect(Collectors.toSet())
                )

                .assigneeId(
                        issue.getAssignee() != null ?
                                issue.getAssignee().getId() : null
                )

                .assigneeName(
                        issue.getAssignee() != null ?
                                issue.getAssignee().getName() : null
                )

                .reporterId(
                        issue.getReporter().getId()
                )

                .reporterName(
                        issue.getReporter().getName()
                )

                .projectId(
                        issue.getProject().getId()
                )

                .projectKey(
                        issue.getProject().getKey()
                )

                .createdAt(
                        issue.getCreatedAt()
                )

                .updatedAt(
                        issue.getUpdatedAt()
                )

                .parentIssueId(
                        issue.getParentIssue() != null
                                ? issue.getParentIssue().getId()
                                : null
                )

                .parentIssueKey(
                        issue.getParentIssue() != null
                                ? issue.getParentIssue().getIssueKey()
                                : null
                )

                

                .build();




    }

}
