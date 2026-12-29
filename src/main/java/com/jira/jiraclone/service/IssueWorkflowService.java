package com.jira.jiraclone.service;

import com.jira.jiraclone.entity.IssueStatus;
import com.jira.jiraclone.exception.WorkspaceOperationException;
import org.springframework.stereotype.Service;

@Service
public class IssueWorkflowService {

    public void validateTransition(
            IssueStatus current,
            IssueStatus target
    ) {

        if (current == target) {

            throw new WorkspaceOperationException(
                    "Issue is already in this status"
            );
        }

        boolean valid =
                switch (current) {

                    case TODO ->
                            target ==
                                    IssueStatus.IN_PROGRESS;

                    case IN_PROGRESS ->
                            target ==
                                    IssueStatus.TODO
                                    ||
                                    target ==
                                            IssueStatus.IN_REVIEW;

                    case IN_REVIEW ->
                            target ==
                                    IssueStatus.IN_PROGRESS
                                    ||
                                    target ==
                                            IssueStatus.DONE;

                    case DONE ->
                            target ==
                                    IssueStatus.IN_PROGRESS;
                };

        if (!valid) {

            throw new WorkspaceOperationException(
                    "Invalid issue status transition from "
                            + current
                            + " to "
                            + target
            );
        }
    }
}
