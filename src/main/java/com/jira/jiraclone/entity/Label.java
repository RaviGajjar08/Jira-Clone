package com.jira.jiraclone.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "labels",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_label_name",
                        columnNames = "name"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Label extends AuditableEntity {

    @Column(
            nullable = false,
            unique = true,
            length = 100
    )
    private String name;
}
