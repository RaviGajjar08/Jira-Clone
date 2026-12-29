package com.jira.jiraclone.util;

public final class ActivityActions {

    private ActivityActions() {
    }

    // User Activities
    public static final String PROFILE_UPDATED = "PROFILE_UPDATED";

    public static final String STATUS_UPDATED = "STATUS_UPDATED";

    public static final String ROLE_UPDATED = "ROLE_UPDATED";

    public static final String USER_DISABLED = "USER_DISABLED";

    public static final String USER_REGISTERED = "USER_REGISTERED";

    public static final String USER_LOGIN = "USER_LOGIN";

    public static final String PASSWORD_CHANGED = "PASSWORD_CHANGED";

    // Project Activities
    public static final String PROJECT_CREATED = "PROJECT_CREATED";

    public static final String PROJECT_UPDATED = "PROJECT_UPDATED";

    public static final String PROJECT_DELETED = "PROJECT_DELETED";

    // Issue Activities
    public static final String ISSUE_CREATED = "ISSUE_CREATED";

    public static final String ISSUE_UPDATED = "ISSUE_UPDATED";

    public static final String ISSUE_ASSIGNED = "ISSUE_ASSIGNED";

    public static final String ISSUE_STATUS_CHANGED = "ISSUE_STATUS_CHANGED";

    public static final String ISSUE_DELETED = "ISSUE_DELETED";

    // Comment Activities
    public static final String COMMENT_ADDED = "COMMENT_ADDED";

    public static final String COMMENT_UPDATED = "COMMENT_UPDATED";

    public static final String COMMENT_DELETED = "COMMENT_DELETED";

    public static final String WORKSPACE_MEMBER_INVITED =
            "WORKSPACE_MEMBER_INVITED";

    public static final String WORKSPACE_INVITATION_ACCEPTED =
            "WORKSPACE_INVITATION_ACCEPTED";

    public static final String WORKSPACE_MEMBER_REMOVED =
            "WORKSPACE_MEMBER_REMOVED";

    public static final String WORKSPACE_MEMBER_ROLE_UPDATED =
            "WORKSPACE_MEMBER_ROLE_UPDATED";

    public static final String PROJECT_MEMBER_ADDED =
            "PROJECT_MEMBER_ADDED";

    public static final String PROJECT_MEMBER_REMOVED =
            "PROJECT_MEMBER_REMOVED";

    public static final String PROJECT_MEMBER_ROLE_UPDATED =
            "PROJECT_MEMBER_ROLE_UPDATED";

    public static final String PROJECT_MEMBER_LEFT =
            "PROJECT_MEMBER_LEFT";

    public static final String PROJECT_ARCHIVED =
            "PROJECT_ARCHIVED";

    public static final String PROJECT_RESTORED =
            "PROJECT_RESTORED";

    public static final String PROJECT_VISIBILITY_CHANGED = "PROJECT_VISIBILITY_CHANGED";


    public static final String ISSUE_LABELS_UPDATED = "ISSUE_LABELS_UPDATED";

    public static final String ISSUE_COMMENT_ADDED =
            "ISSUE_COMMENT_ADDED";

    public static final String ISSUE_COMMENT_UPDATED =
            "ISSUE_COMMENT_UPDATED";

    public static final String ISSUE_COMMENT_DELETED =
            "ISSUE_COMMENT_DELETED";

    public static final String ISSUE_WATCHER_ADDED = "ISSUE_WATCHER_ADDED";

    public static final String ISSUE_WATCHER_REMOVED = "ISSUE_WATCHER_REMOVED";

    public static final String ISSUE_PARENT_CHANGED = "ISSUE_PARENT_CHANGED";
    public static final String ISSUE_PARENT_REMOVED = "ISSUE_PARENT_REMOVED";
    public static final String ISSUE_TYPE_CHANGED = "ISSUE_TYPE_CHANGED";

}