package com.jira.jiraclone.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "issue_comments",
        indexes = {
                @Index(
                        name = "idx_comment_issue",
                        columnList = "issue_id"
                ),
                @Index(
                        name = "idx_comment_author",
                        columnList = "author_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IssueComment extends AuditableEntity {

    @Column(
            nullable = false,
            length = 5000
    )
    private String content;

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
            name = "author_id",
            nullable = false
    )
    private User author;

    @Builder.Default
    @Column(nullable = false)
    private boolean deleted = false;
}
