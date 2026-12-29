package com.jira.jiraclone.controller;

import com.jira.jiraclone.dto.*;
import com.jira.jiraclone.dto.issue.ChangeIssueParentRequest;
import com.jira.jiraclone.dto.issue.ChangeIssueTypeRequest;
import com.jira.jiraclone.dto.issue.IssueProgressResponse;
import com.jira.jiraclone.dto.issue.IssueSubtaskCountResponse;
import com.jira.jiraclone.entity.IssuePriority;
import com.jira.jiraclone.entity.IssueStatus;
import com.jira.jiraclone.entity.IssueType;
import com.jira.jiraclone.response.ApiResponse;
import com.jira.jiraclone.response.PagedResponse;
import com.jira.jiraclone.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class IssueController {

    private final IssueService issueService;

    private final IssueLabelService issueLabelService;

    private final IssueCommentService issueCommentService;

    private final IssueWatcherService
            issueWatcherService;

    private final ActivityLogService
            activityLogService;

    @PostMapping(
            "/projects/{projectId}/issues"
    )
    public ApiResponse<IssueResponse>
    createIssue(
            @PathVariable Long projectId,

            @Valid
            @RequestBody
            CreateIssueRequest request
    ) {

        return ApiResponse
                .<IssueResponse>builder()
                .success(true)
                .message(
                        "Issue created successfully"
                )
                .data(
                        issueService.createIssue(
                                projectId,
                                request
                        )
                )
                .build();
    }

    @GetMapping("/issues/{issueId}")
    public ApiResponse<IssueResponse>
    getIssue(
            @PathVariable Long issueId
    ) {

        return ApiResponse
                .<IssueResponse>builder()
                .success(true)
                .message(
                        "Issue fetched successfully"
                )
                .data(
                        issueService.getIssue(
                                issueId
                        )
                )
                .build();
    }

    @GetMapping(
            "/issues/key/{issueKey}"
    )
    public ApiResponse<IssueResponse>
    getIssueByKey(
            @PathVariable String issueKey
    ) {

        return ApiResponse
                .<IssueResponse>builder()
                .success(true)
                .message(
                        "Issue fetched successfully"
                )
                .data(
                        issueService.getIssueByKey(
                                issueKey
                        )
                )
                .build();
    }

    @GetMapping(
            "/projects/{projectId}/issues"
    )
    public ApiResponse<
            PagedResponse<IssueResponse>
            >
    getProjectIssues(
            @PathVariable Long projectId,

            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction =
                            Sort.Direction.DESC
            )
            Pageable pageable
    ) {

        return ApiResponse
                .<PagedResponse<IssueResponse>>
                        builder()
                .success(true)
                .message(
                        "Issues fetched successfully"
                )
                .data(
                        issueService
                                .getProjectIssues(
                                        projectId,
                                        pageable
                                )
                )
                .build();
    }

    @PutMapping("/issues/{issueId}")
    public ApiResponse<IssueResponse> updateIssue(
            @PathVariable Long issueId,
            @Valid @RequestBody UpdateIssueRequest request
    ) {

        return ApiResponse.<IssueResponse>builder()
                .success(true)
                .message("Issue updated successfully")
                .data(issueService.updateIssue(issueId, request))
                .build();
    }

    @PutMapping(
            "/issues/{issueId}/assignee"
    )
    public ApiResponse<IssueResponse>
    assignIssue(
            @PathVariable Long issueId,

            @Valid
            @RequestBody
            AssignIssueRequest request
    ) {

        return ApiResponse
                .<IssueResponse>builder()
                .success(true)
                .message(
                        "Issue assigned successfully"
                )
                .data(
                        issueService.assignIssue(
                                issueId,
                                request
                        )
                )
                .build();
    }

    @DeleteMapping(
            "/issues/{issueId}/assignee"
    )
    public ApiResponse<IssueResponse>
    unassignIssue(
            @PathVariable Long issueId
    ) {

        return ApiResponse
                .<IssueResponse>builder()
                .success(true)
                .message(
                        "Issue unassigned successfully"
                )
                .data(
                        issueService.unassignIssue(
                                issueId
                        )
                )
                .build();
    }

    @PutMapping(
            "/issues/{issueId}/status"
    )
    public ApiResponse<IssueResponse>
    changeStatus(
            @PathVariable Long issueId,

            @Valid
            @RequestBody
            ChangeIssueStatusRequest request
    ) {

        return ApiResponse
                .<IssueResponse>builder()
                .success(true)
                .message(
                        "Issue status changed successfully"
                )
                .data(
                        issueService.changeStatus(
                                issueId,
                                request
                        )
                )
                .build();
    }

    @DeleteMapping(
            "/issues/{issueId}"
    )
    public ApiResponse<Void>
    deleteIssue(
            @PathVariable Long issueId
    ) {

        issueService.deleteIssue(
                issueId
        );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "Issue deleted successfully"
                )
                .data(null)
                .build();
    }

    @GetMapping(
            "/projects/{projectId}/issues/search"
    )
    public ApiResponse<
            PagedResponse<IssueResponse>
            >
    searchIssues(

            @PathVariable Long projectId,

            @RequestParam(required = false)
            String keyword,

            @RequestParam(required = false)
            IssueStatus status,

            @RequestParam(required = false)
            IssuePriority priority,

            @RequestParam(required = false)
            IssueType type,

            @RequestParam(required = false)
            Long assigneeId,

            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {

        return ApiResponse
                .<PagedResponse<IssueResponse>>
                        builder()
                .success(true)
                .message(
                        "Issues searched successfully"
                )
                .data(
                        issueService.searchIssues(
                                projectId,
                                keyword,
                                status,
                                priority,
                                type,
                                assigneeId,
                                pageable
                        )
                )
                .build();
    }

    @PutMapping(
            "/issues/{issueId}/labels"
    )
    public ApiResponse<Set<String>>
    updateLabels(
            @PathVariable Long issueId,

            @Valid
            @RequestBody
            UpdateIssueLabelsRequest request
    ) {

        return ApiResponse
                .<Set<String>>builder()
                .success(true)
                .message(
                        "Issue labels updated successfully"
                )
                .data(
                        issueLabelService.updateLabels(
                                issueId,
                                request
                        )
                )
                .build();
    }

    @PostMapping(
            "/issues/{issueId}/comments"
    )
    public ApiResponse<IssueCommentResponse>
    addComment(
            @PathVariable Long issueId,

            @Valid
            @RequestBody
            CreateIssueCommentRequest request
    ) {

        return ApiResponse
                .<IssueCommentResponse>builder()
                .success(true)
                .message(
                        "Comment added successfully"
                )
                .data(
                        issueCommentService.addComment(
                                issueId,
                                request
                        )
                )
                .build();
    }

    @GetMapping(
            "/issues/{issueId}/comments"
    )
    public ApiResponse<
            PagedResponse<IssueCommentResponse>
            >
    getComments(
            @PathVariable Long issueId,

            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.ASC
            )
            Pageable pageable
    ) {

        return ApiResponse
                .<PagedResponse<IssueCommentResponse>>
                        builder()
                .success(true)
                .message(
                        "Comments fetched successfully"
                )
                .data(
                        issueCommentService.getComments(
                                issueId,
                                pageable
                        )
                )
                .build();
    }

    @DeleteMapping(
            "/issues/comments/{commentId}"
    )
    public ApiResponse<Void>
    deleteComment(
            @PathVariable Long commentId
    ) {

        issueCommentService.deleteComment(
                commentId
        );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "Comment deleted successfully"
                )
                .data(null)
                .build();
    }

    @PostMapping(
            "/issues/{issueId}/watch"
    )
    public ApiResponse<Void>
    watchIssue(
            @PathVariable Long issueId
    ) {

        issueWatcherService.watchIssue(
                issueId
        );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "You are now watching this issue"
                )
                .data(null)
                .build();
    }

    @DeleteMapping(
            "/issues/{issueId}/watch"
    )
    public ApiResponse<Void>
    unwatchIssue(
            @PathVariable Long issueId
    ) {

        issueWatcherService.unwatchIssue(
                issueId
        );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "You stopped watching this issue"
                )
                .data(null)
                .build();
    }

    @GetMapping(
            "/issues/{issueId}/watchers"
    )
    public ApiResponse<List<Long>>
    getWatchers(
            @PathVariable Long issueId
    ) {

        return ApiResponse
                .<List<Long>>builder()
                .success(true)
                .message(
                        "Issue watchers fetched successfully"
                )
                .data(
                        issueWatcherService
                                .getWatcherIds(
                                        issueId
                                )
                )
                .build();
    }

    @GetMapping(
            "/issues/{issueId}/history"
    )
    public ApiResponse<
            PagedResponse<ActivityLogResponse>
            >
    getIssueHistory(
            @PathVariable Long issueId,

            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {

        issueService.validateIssueAccess(
                issueId
        );

        return ApiResponse
                .<PagedResponse<ActivityLogResponse>>
                        builder()
                .success(true)
                .message(
                        "Issue history fetched successfully"
                )
                .data(
                        activityLogService
                                .getEntityHistory(
                                        "ISSUE",
                                        issueId,
                                        pageable
                                )
                )
                .build();
    }

    @GetMapping(
            "/issues/{issueId}/hierarchy"
    )
    public ApiResponse<IssueHierarchyResponse>
    getIssueHierarchy(
            @PathVariable Long issueId
    ) {

        return ApiResponse
                .<IssueHierarchyResponse>builder()
                .success(true)
                .message(
                        "Issue hierarchy fetched successfully"
                )
                .data(
                        issueService
                                .getIssueHierarchy(
                                        issueId
                                )
                )
                .build();
    }

    @GetMapping(
            "/issues/{issueId}/epic-issues"
    )
    public ApiResponse<List<IssueResponse>>
    getEpicIssues(
            @PathVariable Long issueId
    ) {

        return ApiResponse
                .<List<IssueResponse>>builder()
                .success(true)
                .message(
                        "Epic issues fetched successfully"
                )
                .data(
                        issueService.getEpicIssues(
                                issueId
                        )
                )
                .build();
    }

    @PutMapping("/issues/{issueId}/parent")
    public ResponseEntity<ApiResponse<IssueResponse>> changeParent(
            @PathVariable Long issueId,
            @Valid @RequestBody ChangeIssueParentRequest request,
            Authentication authentication) {

        IssueResponse response =
                issueService.changeParent(
                        issueId,
                        request,
                        authentication
                );

        return ResponseEntity.ok(
                ApiResponse.<IssueResponse>builder()
                        .success(true)
                        .message("Issue parent changed successfully")
                        .data(response)
                        .build()
        );
    }

    @DeleteMapping("/issues/{issueId}/parent")
    public ResponseEntity<ApiResponse<IssueResponse>> removeParent(
            @PathVariable Long issueId,
            Authentication authentication) {

        IssueResponse response =
                issueService.removeParent(
                        issueId,
                        authentication
                );

        return ResponseEntity.ok(
                ApiResponse.<IssueResponse>builder()
                        .success(true)
                        .message("Issue parent removed successfully")
                        .data(response)
                        .build()
        );
    }

    @GetMapping("/issues/{issueId}/subtasks")
    public ResponseEntity<ApiResponse<List<IssueResponse>>> getSubtasks(
            @PathVariable Long issueId,
            Authentication authentication) {

        List<IssueResponse> response =
                issueService.getSubtasks(
                        issueId,
                        authentication
                );

        return ResponseEntity.ok(
                ApiResponse.<List<IssueResponse>>builder()
                        .success(true)
                        .message("Subtasks retrieved successfully")
                        .data(response)
                        .build()
        );
    }

    @GetMapping("/issues/{issueId}/subtasks/count")
    public ResponseEntity<ApiResponse<IssueSubtaskCountResponse>> getSubtaskCount(
            @PathVariable Long issueId,
            Authentication authentication) {

        IssueSubtaskCountResponse response =
                issueService.getSubtaskCount(
                        issueId,
                        authentication
                );

        return ResponseEntity.ok(
                ApiResponse.<IssueSubtaskCountResponse>builder()
                        .success(true)
                        .message("Subtask count retrieved successfully")
                        .data(response)
                        .build()
        );
    }

    @PutMapping("/issues/{issueId}/convert-to-subtask/{parentIssueId}")
    public ResponseEntity<ApiResponse<IssueResponse>> convertToSubtask(
            @PathVariable Long issueId,
            @PathVariable Long parentIssueId,
            Authentication authentication) {

        IssueResponse response =
                issueService.convertToSubtask(
                        issueId,
                        parentIssueId,
                        authentication
                );

        return ResponseEntity.ok(
                ApiResponse.<IssueResponse>builder()
                        .success(true)
                        .message("Issue converted to subtask successfully")
                        .data(response)
                        .build()
        );
    }

    @PutMapping("/issues/{issueId}/convert-from-subtask")
    public ResponseEntity<ApiResponse<IssueResponse>> convertFromSubtask(
            @PathVariable Long issueId,
            @Valid @RequestBody ChangeIssueTypeRequest request,
            Authentication authentication) {

        IssueResponse response =
                issueService.convertFromSubtask(
                        issueId,
                        request,
                        authentication
                );

        return ResponseEntity.ok(
                ApiResponse.<IssueResponse>builder()
                        .success(true)
                        .message("Subtask converted successfully")
                        .data(response)
                        .build()
        );
    }

    @GetMapping("/issues/{issueId}/progress")
    public ResponseEntity<ApiResponse<IssueProgressResponse>> getProgress(
            @PathVariable Long issueId,
            Authentication authentication) {

        IssueProgressResponse response =
                issueService.getIssueProgress(
                        issueId,
                        authentication
                );

        return ResponseEntity.ok(
                ApiResponse.<IssueProgressResponse>builder()
                        .success(true)
                        .message("Issue progress retrieved successfully")
                        .data(response)
                        .build()
        );
    }
}