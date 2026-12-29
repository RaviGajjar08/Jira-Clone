package com.jira.jiraclone.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "projects",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_project_workspace_key",
                        columnNames = {
                                "workspace_id",
                                "project_key"
                        }
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project extends AuditableEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(
            name = "project_key",
            nullable = false,
            length = 10
    )
    private String key;

    @Column(length = 2000)
    private String description;

    private String iconUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProjectVisibility visibility =
            ProjectVisibility.WORKSPACE;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "workspace_id",
            nullable = false
    )
    private Workspace workspace;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProjectStatus status =
            ProjectStatus.ACTIVE;


    @Builder.Default
    @Column(nullable = false)
    private Long nextIssueNumber = 1L;
}


