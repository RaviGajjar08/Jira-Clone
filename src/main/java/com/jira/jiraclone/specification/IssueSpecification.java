package com.jira.jiraclone.specification;



import com.jira.jiraclone.entity.*;
import org.springframework.data.jpa.domain.Specification;

public final class IssueSpecification {

    private IssueSpecification() {
    }

    public static Specification<Issue>
    belongsToProject(
            Long projectId
    ) {

        return (root, query, cb) ->
                cb.equal(
                        root.get("project")
                                .get("id"),
                        projectId
                );
    }

    public static Specification<Issue>
    notDeleted() {

        return (root, query, cb) ->
                cb.isFalse(
                        root.get("deleted")
                );
    }

    public static Specification<Issue>
    keyword(
            String keyword
    ) {

        return (root, query, cb) -> {

            if (keyword == null
                    || keyword.isBlank()) {

                return cb.conjunction();
            }

            String value =
                    "%"
                            + keyword
                            .trim()
                            .toLowerCase()
                            + "%";

            return cb.or(

                    cb.like(
                            cb.lower(
                                    root.get("title")
                            ),
                            value
                    ),

                    cb.like(
                            cb.lower(
                                    root.get("issueKey")
                            ),
                            value
                    ),

                    cb.like(
                            cb.lower(
                                    root.get("description")
                            ),
                            value
                    )
            );
        };
    }

    public static Specification<Issue>
    hasStatus(
            IssueStatus status
    ) {

        return (root, query, cb) -> {

            if (status == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get("status"),
                    status
            );
        };
    }

    public static Specification<Issue>
    hasPriority(
            IssuePriority priority
    ) {

        return (root, query, cb) -> {

            if (priority == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get("priority"),
                    priority
            );
        };
    }

    public static Specification<Issue>
    hasType(
            IssueType type
    ) {

        return (root, query, cb) -> {

            if (type == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get("type"),
                    type
            );
        };
    }

    public static Specification<Issue>
    assignedTo(
            Long userId
    ) {

        return (root, query, cb) -> {

            if (userId == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get("assignee")
                            .get("id"),
                    userId
            );
        };
    }
}
