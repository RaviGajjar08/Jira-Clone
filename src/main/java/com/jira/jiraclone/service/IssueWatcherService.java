package com.jira.jiraclone.service;

import com.jira.jiraclone.entity.Issue;
import com.jira.jiraclone.entity.IssueWatcher;
import com.jira.jiraclone.entity.User;
import com.jira.jiraclone.exception.WorkspaceOperationException;
import com.jira.jiraclone.repository.IssueWatcherRepository;
import com.jira.jiraclone.util.ActivityActions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IssueWatcherService {

    private final IssueWatcherRepository
            watcherRepository;

    private final IssueService issueService;

    private final CurrentUserService
            currentUserService;

    private final ProjectPermissionService
            projectPermissionService;

    private final ActivityLogService
            activityLogService;

    @Transactional
    public void watchIssue(
            Long issueId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                issueService.getActiveIssue(
                        issueId
                );

        projectPermissionService
                .requireProjectAccess(
                        issue.getProject(),
                        currentUser
                );

        if (watcherRepository
                .existsByIssueAndUser(
                        issue,
                        currentUser
                )) {

            throw new WorkspaceOperationException(
                    "You are already watching this issue"
            );
        }

        IssueWatcher watcher =
                IssueWatcher.builder()
                        .issue(issue)
                        .user(currentUser)
                        .build();

        watcherRepository.save(watcher);

        activityLogService.logActivity(
                ActivityActions.ISSUE_WATCHER_ADDED,
                "ISSUE",
                issue.getId(),
                currentUser.getEmail(),
                currentUser.getEmail()
                        + " started watching "
                        + issue.getIssueKey()
        );
    }

    @Transactional
    public void unwatchIssue(
            Long issueId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                issueService.getActiveIssue(
                        issueId
                );

        IssueWatcher watcher =
                watcherRepository
                        .findByIssueAndUser(
                                issue,
                                currentUser
                        )
                        .orElseThrow(() ->
                                new WorkspaceOperationException(
                                        "You are not watching this issue"
                                )
                        );

        watcherRepository.delete(watcher);

        activityLogService.logActivity(
                ActivityActions.ISSUE_WATCHER_REMOVED,
                "ISSUE",
                issue.getId(),
                currentUser.getEmail(),
                currentUser.getEmail()
                        + " stopped watching "
                        + issue.getIssueKey()
        );
    }

    @Transactional(readOnly = true)
    public List<Long> getWatcherIds(
            Long issueId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                issueService.getActiveIssue(
                        issueId
                );

        projectPermissionService
                .requireProjectAccess(
                        issue.getProject(),
                        currentUser
                );

        return watcherRepository
                .findByIssue(issue)
                .stream()
                .map(
                        watcher ->
                                watcher.getUser().getId()
                )
                .toList();
    }
}
