package com.jira.jiraclone.controller;

import com.jira.jiraclone.dto.WorkspaceInvitationResponse;
import com.jira.jiraclone.response.ApiResponse;
import com.jira.jiraclone.service.WorkspaceInvitationService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/workspace-invitations")
@RequiredArgsConstructor
public class WorkspaceInvitationController {

    private final WorkspaceInvitationService
            workspaceInvitationService;


    /*
     * =========================================================
     * CURRENT USER INVITATIONS
     * =========================================================
     *
     * Used by the dashboard.
     */

    @GetMapping("/my")
    public ApiResponse<List<WorkspaceInvitationResponse>>
    getMyInvitations() {

        return ApiResponse
                .<List<WorkspaceInvitationResponse>>builder()
                .success(true)
                .message(
                        "Invitations fetched successfully"
                )
                .data(
                        workspaceInvitationService
                                .getMyPendingInvitations()
                )
                .build();
    }


    /*
     * =========================================================
     * GET INVITATION BY EMAIL TOKEN
     * =========================================================
     */

    @GetMapping("/{token}")
    public ApiResponse<WorkspaceInvitationResponse>
    getInvitation(
            @PathVariable String token
    ) {

        return ApiResponse
                .<WorkspaceInvitationResponse>builder()
                .success(true)
                .message(
                        "Invitation fetched successfully"
                )
                .data(
                        workspaceInvitationService
                                .getInvitationByToken(
                                        token
                                )
                )
                .build();
    }


    /*
     * =========================================================
     * ACCEPT INVITATION USING EMAIL TOKEN
     * =========================================================
     */

    @PostMapping("/{token}/accept")
    public ApiResponse<Void>
    acceptInvitation(
            @PathVariable String token
    ) {

        workspaceInvitationService
                .acceptInvitation(
                        token
                );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "Invitation accepted successfully"
                )
                .data(null)
                .build();
    }


    /*
     * =========================================================
     * REJECT INVITATION USING EMAIL TOKEN
     * =========================================================
     */

    @PostMapping("/{token}/reject")
    public ApiResponse<Void>
    rejectInvitation(
            @PathVariable String token
    ) {

        workspaceInvitationService
                .rejectInvitation(
                        token
                );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "Invitation rejected successfully"
                )
                .data(null)
                .build();
    }


    /*
     * =========================================================
     * ACCEPT INVITATION FROM DASHBOARD
     * =========================================================
     *
     * No token is exposed to the frontend.
     *
     * The backend validates that the invitation belongs
     * to the currently authenticated user's email.
     */

    @PostMapping(
            "/{invitationId}/accept-in-app"
    )
    public ApiResponse<Void>
    acceptInvitationInApp(
            @PathVariable Long invitationId
    ) {

        workspaceInvitationService
                .acceptInvitationInApp(
                        invitationId
                );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "Invitation accepted successfully"
                )
                .data(null)
                .build();
    }


    /*
     * =========================================================
     * REJECT INVITATION FROM DASHBOARD
     * =========================================================
     */

    @PostMapping(
            "/{invitationId}/reject-in-app"
    )
    public ApiResponse<Void>
    rejectInvitationInApp(
            @PathVariable Long invitationId
    ) {

        workspaceInvitationService
                .rejectInvitationInApp(
                        invitationId
                );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "Invitation rejected successfully"
                )
                .data(null)
                .build();
    }

}