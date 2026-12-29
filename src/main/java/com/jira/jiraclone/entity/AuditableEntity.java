package com.jira.jiraclone.entity;

import com.jira.jiraclone.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.*;
import org.springframework.data.jpa.domain.support
        .AuditingEntityListener;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(
        AuditingEntityListener.class
)
public abstract class AuditableEntity
        extends BaseEntity {

    @CreatedBy
    private String createdBy;

    @LastModifiedBy
    private String updatedBy;
}