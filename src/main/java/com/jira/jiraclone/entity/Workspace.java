package com.jira.jiraclone.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "workspaces")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Workspace
        extends AuditableEntity {

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    private String logoUrl;

    private boolean deleted;
}
