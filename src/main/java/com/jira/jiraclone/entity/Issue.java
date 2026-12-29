package com.jira.jiraclone.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "issues",
        indexes = {
                @Index(
                        name = "idx_issue_project",
                        columnList = "project_id"
                ),
                @Index(
                        name = "idx_issue_status",
                        columnList = "status"
                ),
                @Index(
                        name = "idx_issue_assignee",
                        columnList = "assignee_id"
                ),
                @Index(
                        name = "idx_issue_key",
                        columnList = "issue_key"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Issue extends AuditableEntity {

    @Column(
            name = "issue_key",
            nullable = false,
            unique = true,
            length = 30
    )
    private String issueKey;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 10000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IssueType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IssuePriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable =false)
    private IssueStatus status;

    private LocalDate dueDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="assignee_id")
    private User assignee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="reporter_id")
    private User reporter;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="project_id")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_issue_id")
    private Issue parentIssue;

    @Builder.Default
    @Column(nullable = false)
    private boolean deleted = false;

    @ManyToMany
    @JoinTable(
            name = "issue_labels",
            joinColumns = @JoinColumn(
                    name = "issue_id"
            ),
            inverseJoinColumns = @JoinColumn(
                    name = "label_id"
            ),
            uniqueConstraints = {
                    @UniqueConstraint(
                            name = "uk_issue_label",
                            columnNames = {
                                    "issue_id",
                                    "label_id"
                            }
                    )
            }
    )
    @Builder.Default
    private Set<Label> labels = new HashSet<>();


}
