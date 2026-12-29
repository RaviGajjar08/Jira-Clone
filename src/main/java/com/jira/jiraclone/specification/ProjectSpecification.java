package com.jira.jiraclone.specification;

import com.jira.jiraclone.entity.Project;
import com.jira.jiraclone.entity.ProjectStatus;
import com.jira.jiraclone.entity.ProjectVisibility;
import com.jira.jiraclone.entity.Workspace;
import org.springframework.data.jpa.domain.Specification;

public class ProjectSpecification {

    private ProjectSpecification() {
    }

    public static Specification<Project> hasWorkspace(
            Workspace workspace
    ) {

        return (root, query, cb) ->

                workspace == null
                        ? cb.conjunction()
                        : cb.equal(
                        root.get("workspace"),
                        workspace
                );
    }

    public static Specification<Project> hasVisibility(
            ProjectVisibility visibility
    ) {

        return (root, query, cb) ->

                visibility == null
                        ? cb.conjunction()
                        : cb.equal(
                        root.get("visibility"),
                        visibility
                );
    }

    public static Specification<Project> hasStatus(
            ProjectStatus status
    ) {

        return (root, query, cb) ->

                status == null
                        ? cb.conjunction()
                        : cb.equal(
                        root.get("status"),
                        status
                );
    }

    public static Specification<Project> hasKeyword(
            String keyword
    ) {

        return (root, query, cb) -> {

            if (keyword == null
                    || keyword.isBlank()) {

                return cb.conjunction();
            }

            String pattern =
                    "%" + keyword.toLowerCase() + "%";

            return cb.or(

                    cb.like(
                            cb.lower(
                                    root.get("name")
                            ),
                            pattern
                    ),

                    cb.like(
                            cb.lower(
                                    root.get("key")
                            ),
                            pattern
                    )
            );
        };
    }
}