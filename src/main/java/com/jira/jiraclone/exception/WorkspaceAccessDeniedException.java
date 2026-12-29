package com.jira.jiraclone.exception;

public class WorkspaceAccessDeniedException
        extends RuntimeException {

    public WorkspaceAccessDeniedException(
            String message
    ) {
        super(message);
    }
}