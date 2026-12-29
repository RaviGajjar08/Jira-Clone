package com.jira.jiraclone.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "issue_watchers",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_issue_watcher",
                        columnNames = {
                                "issue_id",
                                "user_id"
                        }
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IssueWatcher extends AuditableEntity {

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "issue_id",
            nullable = false
    )
    private Issue issue;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "user_id",
            nullable = false
    )
    private User user;
}