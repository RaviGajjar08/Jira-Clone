package com.jira.jiraclone.service;

import com.jira.jiraclone.dto.CreateIssueCommentRequest;
import com.jira.jiraclone.dto.IssueCommentResponse;
import com.jira.jiraclone.entity.Issue;
import com.jira.jiraclone.entity.IssueComment;
import com.jira.jiraclone.entity.User;
import com.jira.jiraclone.exception.ResourceNotFoundException;
import com.jira.jiraclone.exception.WorkspaceAccessDeniedException;
import com.jira.jiraclone.mapper.IssueCommentMapper;
import com.jira.jiraclone.repository.IssueCommentRepository;
import com.jira.jiraclone.response.PagedResponse;
import com.jira.jiraclone.util.ActivityActions;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IssueCommentService {

    private final IssueCommentRepository
            commentRepository;

    private final IssueService issueService;

    private final CurrentUserService
            currentUserService;

    private final ProjectPermissionService
            projectPermissionService;

    private final IssueCommentMapper
            commentMapper;

    private final ActivityLogService
            activityLogService;

    @Transactional
    public IssueCommentResponse addComment(
            Long issueId,
            CreateIssueCommentRequest request
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                issueService.getActiveIssue(
                        issueId
                );

        projectPermissionService
                .requireProjectAccess(
                        issue.getProject(),
                        currentUser
                );

        IssueComment comment =
                IssueComment.builder()
                        .content(
                                request.getContent()
                                        .trim()
                        )
                        .issue(issue)
                        .author(currentUser)
                        .deleted(false)
                        .build();

        commentRepository.save(comment);

        activityLogService.logActivity(
                ActivityActions.ISSUE_COMMENT_ADDED,
                "ISSUE",
                issue.getId(),
                currentUser.getEmail(),
                "Added comment to "
                        + issue.getIssueKey()
        );

        return commentMapper.toResponse(
                comment
        );
    }

    @Transactional(readOnly = true)
    public PagedResponse<IssueCommentResponse>
    getComments(
            Long issueId,
            Pageable pageable
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                issueService.getActiveIssue(
                        issueId
                );

        projectPermissionService
                .requireProjectAccess(
                        issue.getProject(),
                        currentUser
                );

        Page<IssueComment> page =
                commentRepository
                        .findByIssueAndDeletedFalse(
                                issue,
                                pageable
                        );

        List<IssueCommentResponse> content =
                page.getContent()
                        .stream()
                        .map(
                                commentMapper::toResponse
                        )
                        .toList();

        return PagedResponse
                .<IssueCommentResponse>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(
                        page.getTotalElements()
                )
                .totalPages(
                        page.getTotalPages()
                )
                .last(page.isLast())
                .build();
    }

    @Transactional
    public void deleteComment(
            Long commentId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        IssueComment comment =
                commentRepository
                        .findById(commentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Comment not found"
                                )
                        );

        if (comment.isDeleted()) {

            throw new ResourceNotFoundException(
                    "Comment not found"
            );
        }

        Issue issue =
                comment.getIssue();

        boolean author =
                comment.getAuthor()
                        .getId()
                        .equals(
                                currentUser.getId()
                        );

        boolean projectAdmin =
                isProjectAdmin(
                        issue,
                        currentUser
                );

        if (!author && !projectAdmin) {

            throw new WorkspaceAccessDeniedException(
                    "You cannot delete this comment"
            );
        }

        comment.setDeleted(true);

        commentRepository.save(comment);

        activityLogService.logActivity(
                ActivityActions.ISSUE_COMMENT_DELETED,
                "ISSUE",
                issue.getId(),
                currentUser.getEmail(),
                "Deleted comment from "
                        + issue.getIssueKey()
        );
    }

    private boolean isProjectAdmin(
            Issue issue,
            User user
    ) {

        try {

            projectPermissionService
                    .requireProjectManagementPermission(
                            issue.getProject(),
                            user
                    );

            return true;

        } catch (RuntimeException ex) {

            return false;
        }
    }
}