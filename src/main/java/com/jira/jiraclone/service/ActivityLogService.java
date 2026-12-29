package com.jira.jiraclone.service;

import com.jira.jiraclone.dto.ActivityLogResponse;
import com.jira.jiraclone.entity.ActivityLog;
import com.jira.jiraclone.repository.ActivityLogRepository;
import com.jira.jiraclone.response.PagedResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class
ActivityLogService {

    private final ActivityLogRepository repository;

    public void logActivity(

            String action,

            String entityType,

            Long entityId,

            String performedBy,

            String description
    ) {

        ActivityLog log =
                ActivityLog.builder()
                        .action(action)
                        .entityType(entityType)
                        .entityId(entityId)
                        .performedBy(performedBy)
                        .description(description)
                        .build();

        repository.save(log);
    }

    public PagedResponse<ActivityLogResponse> getEntityHistory(

            String entityType,

            Long entityId,

            Pageable pageable
    ) {

        Page<ActivityLogResponse> page =
                repository
                        .findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
                                entityType,
                                entityId,
                                pageable
                        )
                        .map(log ->
                                ActivityLogResponse.builder()
                                        .id(log.getId())
                                        .action(log.getAction())
                                        .entityType(log.getEntityType())
                                        .entityId(log.getEntityId())
                                        .performedBy(log.getPerformedBy())
                                        .description(log.getDescription())
                                        .createdAt(log.getCreatedAt())
                                        .build()
                        );

        return PagedResponse.of(page);
    }
}