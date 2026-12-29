package com.jira.jiraclone.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "activity_logs",
        indexes = {
                @Index(
                        name = "idx_activity_entity",
                        columnList = "entityType, entityId"
                ),
                @Index(
                        name = "idx_activity_created",
                        columnList = "createdAt"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityLog extends BaseEntity {

    private String action;

    private String entityType;

    private Long entityId;

    private String performedBy;

    @Column(length = 2000)
    private String description;

    private String ipAddress;

    @Column(length = 500)
    private String userAgent;
}