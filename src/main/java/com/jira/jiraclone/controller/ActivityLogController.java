package com.jira.jiraclone.controller;

import com.jira.jiraclone.dto.ActivityLogResponse;
import com.jira.jiraclone.response.ApiResponse;
import com.jira.jiraclone.response.PagedResponse;
import com.jira.jiraclone.service.ActivityLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityLogController {

    private final ActivityLogService activityLogService;

    @GetMapping
    public ApiResponse<PagedResponse<ActivityLogResponse>> getHistory(

            @RequestParam String entityType,

            @RequestParam Long entityId,

            @PageableDefault(size = 20)
            Pageable pageable
    ) {

        return ApiResponse
                .<PagedResponse<ActivityLogResponse>>builder()
                .success(true)
                .message("History fetched successfully")
                .data(
                        activityLogService.getEntityHistory(
                                entityType,
                                entityId,
                                pageable
                        )
                )
                .build();
    }
}