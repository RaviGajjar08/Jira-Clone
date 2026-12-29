package com.jira.jiraclone.service;


import com.jira.jiraclone.dto.UpdateIssueLabelsRequest;
import com.jira.jiraclone.entity.Issue;
import com.jira.jiraclone.entity.Label;
import com.jira.jiraclone.entity.User;
import com.jira.jiraclone.exception.WorkspaceOperationException;
import com.jira.jiraclone.repository.IssueRepository;
import com.jira.jiraclone.repository.LabelRepository;
import com.jira.jiraclone.util.ActivityActions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IssueLabelService {

    private final IssueRepository issueRepository;

    private final LabelRepository labelRepository;

    private final IssueService issueService;

    private final CurrentUserService currentUserService;

    private final ProjectPermissionService
            projectPermissionService;

    private final ActivityLogService
            activityLogService;

    @Transactional
    public Set<String> updateLabels(
            Long issueId,
            UpdateIssueLabelsRequest request
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                issueService.getActiveIssue(
                        issueId
                );

        projectPermissionService
                .requireIssueEditPermission(
                        issue.getProject(),
                        currentUser
                );

        Set<String> normalizedNames =
                request.getLabels()
                        .stream()
                        .map(String::trim)
                        .filter(name -> !name.isBlank())
                        .map(String::toLowerCase)
                        .collect(Collectors.toSet());

        if (normalizedNames.size() > 20) {

            throw new WorkspaceOperationException(
                    "An issue can have a maximum of 20 labels"
            );
        }

        Set<Label> labels =
                new HashSet<>();

        for (String name : normalizedNames) {

            if (name.length() > 100) {

                throw new WorkspaceOperationException(
                        "Label cannot exceed 100 characters"
                );
            }

            Label label =
                    labelRepository
                            .findByNameIgnoreCase(name)
                            .orElseGet(() ->
                                    labelRepository.save(
                                            Label.builder()
                                                    .name(name)
                                                    .build()
                                    )
                            );

            labels.add(label);
        }

        issue.setLabels(labels);

        issueRepository.save(issue);

        activityLogService.logActivity(
                ActivityActions.ISSUE_LABELS_UPDATED,
                "ISSUE",
                issue.getId(),
                currentUser.getEmail(),
                "Updated labels for "
                        + issue.getIssueKey()
        );

        return labels
                .stream()
                .map(Label::getName)
                .collect(Collectors.toSet());
    }
}
