package com.jira.jiraclone.service;

import com.jira.jiraclone.entity.Issue;
import com.jira.jiraclone.entity.IssueType;
import com.jira.jiraclone.exception.WorkspaceOperationException;
import com.jira.jiraclone.repository.IssueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IssueHierarchyService {

    private final IssueRepository issueRepository;

    public void validateParent(Issue child, Issue parent) {
        if (child == null) {
            throw new WorkspaceOperationException("Child issue is required");
        }

        if (child.getType() == IssueType.SUBTASK && parent == null) {
            throw new WorkspaceOperationException(
                    "A subtask must have a parent issue"
            );
        }

        if (parent == null) {
            return;
        }

        if (child.getProject() == null || parent.getProject() == null) {
            throw new WorkspaceOperationException(
                    "Both issues must belong to a project"
            );
        }

        if (!child.getProject().getId().equals(parent.getProject().getId())) {
            throw new WorkspaceOperationException(
                    "Parent issue must belong to the same project"
            );
        }

        if (child.getId() != null && child.getId().equals(parent.getId())) {
            throw new WorkspaceOperationException(
                    "An issue cannot be its own parent"
            );
        }

        if (child.getType() == IssueType.EPIC) {
            throw new WorkspaceOperationException(
                    "An Epic cannot have a parent issue"
            );
        }

        if (child.getType() == IssueType.SUBTASK) {
            validateSubtaskParent(parent);
            return;
        }

        if (parent.getType() != IssueType.EPIC) {
            throw new WorkspaceOperationException(
                    "Only an Epic can be the parent of " + child.getType()
            );
        }
    }

    public void validateCanConvertToSubtask(
            Issue issue,
            Issue parent
    ) {
        if (issue == null) {
            throw new WorkspaceOperationException("Issue is required");
        }

        if (issue.getType() == IssueType.SUBTASK) {
            throw new WorkspaceOperationException(
                    "Issue is already a subtask"
            );
        }

        if (issue.getType() == IssueType.EPIC) {
            throw new WorkspaceOperationException(
                    "An Epic cannot be converted to a subtask"
            );
        }

        validateParentAsSubtask(issue, parent);
    }

    public void validateCanConvertToNormalIssue(Issue issue) {
        if (issue == null) {
            throw new WorkspaceOperationException("Issue is required");
        }

        if (issue.getType() != IssueType.SUBTASK) {
            throw new WorkspaceOperationException(
                    "Only a subtask can be converted to a normal issue"
            );
        }

        if (hasChildren(issue)) {
            throw new WorkspaceOperationException(
                    "A subtask with children cannot be converted"
            );
        }
    }

    public boolean hasChildren(Issue issue) {
        if (issue == null || issue.getId() == null) {
            return false;
        }

        return !issueRepository
                .findByParentIssueAndDeletedFalse(issue)
                .isEmpty();
    }

    public List<Issue> getChildren(Issue issue) {
        if (issue == null || issue.getId() == null) {
            return List.of();
        }

        return issueRepository
                .findByParentIssueAndDeletedFalse(issue);
    }

    private void validateParentAsSubtask(
            Issue issue,
            Issue parent
    ) {
        if (parent == null) {
            throw new WorkspaceOperationException(
                    "A subtask must have a parent issue"
            );
        }

        if (issue.getProject() == null || parent.getProject() == null) {
            throw new WorkspaceOperationException(
                    "Both issues must belong to a project"
            );
        }

        if (!issue.getProject().getId().equals(parent.getProject().getId())) {
            throw new WorkspaceOperationException(
                    "Parent issue must belong to the same project"
            );
        }

        if (issue.getId() != null && issue.getId().equals(parent.getId())) {
            throw new WorkspaceOperationException(
                    "An issue cannot be its own parent"
            );
        }

        validateSubtaskParent(parent);
    }

    private void validateSubtaskParent(Issue parent) {
        if (parent.getType() == IssueType.SUBTASK) {
            throw new WorkspaceOperationException(
                    "A subtask cannot have another subtask as its parent"
            );
        }

        if (parent.getType() != IssueType.STORY
                && parent.getType() != IssueType.TASK
                && parent.getType() != IssueType.BUG) {
            throw new WorkspaceOperationException(
                    "A subtask can only belong to a Story, Task, or Bug"
            );
        }
    }
}
