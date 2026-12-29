package com.jira.jiraclone.controller;

import com.jira.jiraclone.dto.*;
import com.jira.jiraclone.response.ApiResponse;
import com.jira.jiraclone.service.WorkspaceInvitationService;
import com.jira.jiraclone.service.WorkspaceMemberService;
import com.jira.jiraclone.service.WorkspaceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    private final WorkspaceInvitationService
            workspaceInvitationService;

    private final WorkspaceMemberService
            workspaceMemberService;

    /*
     * =========================================================
     * WORKSPACES
     * =========================================================
     */

    @PostMapping
    public ApiResponse<WorkspaceResponse>
    createWorkspace(
            @Valid
            @RequestBody
            CreateWorkspaceRequest request,

            Authentication authentication
    ) {

        return ApiResponse
                .<WorkspaceResponse>builder()
                .success(true)
                .message(
                        "Workspace created"
                )
                .data(
                        workspaceService
                                .createWorkspace(
                                        request,
                                        authentication
                                )
                )
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<WorkspaceResponse>
    getWorkspace(
            @PathVariable Long id
    ) {

        return ApiResponse
                .<WorkspaceResponse>builder()
                .success(true)
                .message(
                        "Workspace fetched successfully"
                )
                .data(
                        workspaceService
                                .getWorkspace(id)
                )
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<WorkspaceResponse>
    updateWorkspace(
            @PathVariable Long id,

            @Valid
            @RequestBody
            UpdateWorkspaceRequest request
    ) {

        return ApiResponse
                .<WorkspaceResponse>builder()
                .success(true)
                .message(
                        "Workspace updated successfully"
                )
                .data(
                        workspaceService
                                .updateWorkspace(
                                        id,
                                        request
                                )
                )
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void>
    deleteWorkspace(
            @PathVariable Long id
    ) {

        workspaceService
                .deleteWorkspace(id);

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "Workspace deleted successfully"
                )
                .data(null)
                .build();
    }

    @GetMapping("/my")
    public ApiResponse<List<WorkspaceResponse>>
    myWorkspaces() {

        return ApiResponse
                .<List<WorkspaceResponse>>builder()
                .success(true)
                .message(
                        "Workspaces fetched successfully"
                )
                .data(
                        workspaceService
                                .getMyWorkspaces()
                )
                .build();
    }

    /*
     * =========================================================
     * WORKSPACE INVITATIONS
     * =========================================================
     */

    @PostMapping("/{id}/invitations")
    public ApiResponse<WorkspaceInvitationResponse>
    inviteMember(
            @PathVariable Long id,

            @Valid
            @RequestBody
            InviteWorkspaceMemberRequest request
    ) {

        return ApiResponse
                .<WorkspaceInvitationResponse>builder()
                .success(true)
                .message(
                        "Invitation sent successfully"
                )
                .data(
                        workspaceInvitationService
                                .inviteMember(
                                        id,
                                        request
                                )
                )
                .build();
    }

    @GetMapping("/{id}/invitations")
    public ApiResponse<List<WorkspaceInvitationResponse>>
    getInvitations(
            @PathVariable Long id
    ) {

        return ApiResponse
                .<List<WorkspaceInvitationResponse>>builder()
                .success(true)
                .message(
                        "Invitations fetched successfully"
                )
                .data(
                        workspaceInvitationService
                                .getPendingInvitations(
                                        id
                                )
                )
                .build();
    }

    /*
     * Resend a pending invitation.
     *
     * Generates a new token and extends the
     * invitation expiry by another 24 hours.
     */
    @PostMapping(
            "/{id}/invitations/{invitationId}/resend"
    )
    public ApiResponse<WorkspaceInvitationResponse>
    resendInvitation(
            @PathVariable Long id,
            @PathVariable Long invitationId
    ) {

        return ApiResponse
                .<WorkspaceInvitationResponse>builder()
                .success(true)
                .message(
                        "Invitation resent successfully"
                )
                .data(
                        workspaceInvitationService
                                .resendInvitation(
                                        id,
                                        invitationId
                                )
                )
                .build();
    }

    /*
     * Cancel a pending invitation.
     */
    @DeleteMapping(
            "/{id}/invitations/{invitationId}"
    )
    public ApiResponse<Void>
    cancelInvitation(
            @PathVariable Long id,
            @PathVariable Long invitationId
    ) {

        workspaceInvitationService
                .cancelInvitation(
                        id,
                        invitationId
                );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "Invitation cancelled successfully"
                )
                .data(null)
                .build();
    }

    /*
     * =========================================================
     * WORKSPACE MEMBERS
     * =========================================================
     */

    @GetMapping("/{id}/members")
    public ApiResponse<List<WorkspaceMemberResponse>>
    getMembers(
            @PathVariable Long id
    ) {

        return ApiResponse
                .<List<WorkspaceMemberResponse>>builder()
                .success(true)
                .message(
                        "Workspace members fetched successfully"
                )
                .data(
                        workspaceMemberService
                                .getMembers(id)
                )
                .build();
    }

    @PutMapping(
            "/{id}/members/{userId}/role"
    )
    public ApiResponse<WorkspaceMemberResponse>
    updateMemberRole(
            @PathVariable Long id,
            @PathVariable Long userId,

            @Valid
            @RequestBody
            UpdateWorkspaceMemberRoleRequest request
    ) {

        return ApiResponse
                .<WorkspaceMemberResponse>builder()
                .success(true)
                .message(
                        "Member role updated successfully"
                )
                .data(
                        workspaceMemberService
                                .updateMemberRole(
                                        id,
                                        userId,
                                        request
                                )
                )
                .build();
    }

    @DeleteMapping(
            "/{id}/members/{userId}"
    )
    public ApiResponse<Void>
    removeMember(
            @PathVariable Long id,
            @PathVariable Long userId
    ) {

        workspaceMemberService
                .removeMember(
                        id,
                        userId
                );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "Member removed successfully"
                )
                .data(null)
                .build();
    }
}