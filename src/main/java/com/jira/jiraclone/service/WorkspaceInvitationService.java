package com.jira.jiraclone.service;

import com.jira.jiraclone.dto.*;
import com.jira.jiraclone.entity.*;
import com.jira.jiraclone.exception.ResourceNotFoundException;
import com.jira.jiraclone.mapper.WorkspaceInvitationMapper;
import com.jira.jiraclone.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;


@Service
@RequiredArgsConstructor
public class WorkspaceInvitationService {

    private final WorkspaceRepository workspaceRepository;

    private final WorkspaceInvitationRepository invitationRepository;

    private final WorkspaceMemberRepository memberRepository;

    private final UserRepository userRepository;

    private final CurrentUserService currentUserService;

    private final WorkspacePermissionService permissionService;

    private final WorkspaceInvitationMapper invitationMapper;

    private final EmailService emailService;

    private final ActivityLogService activityLogService;


    /*
     * =========================================================
     * INVITE MEMBER
     * =========================================================
     */

    @Transactional
    public WorkspaceInvitationResponse inviteMember(
            Long workspaceId,
            InviteWorkspaceMemberRequest request
    ) {

        User currentUser =
                currentUserService
                        .getCurrentUser();

        Workspace workspace =
                getActiveWorkspace(
                        workspaceId
                );

        permissionService
                .requireAdminOrOwner(
                        workspace,
                        currentUser
                );


        /*
         * Ownership should not be assigned through
         * the normal invitation flow.
         */
        if (
                request.getRole() ==
                        WorkspaceRole.OWNER
        ) {

            throw new IllegalArgumentException(
                    "Cannot invite a member as OWNER"
            );
        }


        String email =
                request
                        .getEmail()
                        .trim()
                        .toLowerCase();


        /*
         * Prevent inviting someone who is already
         * a member of this workspace.
         */
        userRepository
                .findByEmailAndDeletedFalse(
                        email
                )
                .ifPresent(
                        user -> {

                            if (
                                    memberRepository
                                            .existsByWorkspaceAndUser(
                                                    workspace,
                                                    user
                                            )
                            ) {

                                throw new IllegalArgumentException(
                                        "User is already a workspace member"
                                );
                            }
                        }
                );


        /*
         * Prevent duplicate pending invitations.
         */
        invitationRepository
                .findByWorkspaceAndEmailAndStatus(
                        workspace,
                        email,
                        InvitationStatus.PENDING
                )
                .ifPresent(
                        invitation -> {

                            throw new IllegalArgumentException(
                                    "A pending invitation already exists"
                            );
                        }
                );


        String token =
                generateSecureToken();


        WorkspaceInvitation invitation =
                WorkspaceInvitation
                        .builder()
                        .email(
                                email
                        )
                        .token(
                                token
                        )
                        .workspace(
                                workspace
                        )
                        .role(
                                request.getRole()
                        )
                        .status(
                                InvitationStatus.PENDING
                        )
                        .expiryDate(
                                LocalDateTime
                                        .now()
                                        .plusHours(24)
                        )
                        .build();


        invitationRepository.save(
                invitation
        );


        /*
         * Existing email invitation.
         *
         * This remains unchanged.
         */
        emailService
                .sendWorkspaceInvitationEmail(
                        email,
                        workspace.getName(),
                        token
                );


        activityLogService
                .logActivity(
                        "WORKSPACE_MEMBER_INVITED",
                        "WORKSPACE",
                        workspace.getId(),
                        currentUser.getEmail(),
                        "Invited "
                                + email
                                + " to workspace"
                );


        return invitationMapper
                .toResponse(
                        invitation
                );
    }


    /*
     * =========================================================
     * GET WORKSPACE PENDING INVITATIONS
     * =========================================================
     *
     * OWNER / ADMIN management screen.
     */

    public List<WorkspaceInvitationResponse>
    getPendingInvitations(
            Long workspaceId
    ) {

        User currentUser =
                currentUserService
                        .getCurrentUser();


        Workspace workspace =
                getActiveWorkspace(
                        workspaceId
                );


        permissionService
                .requireAdminOrOwner(
                        workspace,
                        currentUser
                );


        return invitationRepository
                .findByWorkspaceAndStatus(
                        workspace,
                        InvitationStatus.PENDING
                )
                .stream()
                .map(
                        invitationMapper::toResponse
                )
                .toList();
    }


    /*
     * =========================================================
     * GET CURRENT USER PENDING INVITATIONS
     * =========================================================
     *
     * Used by Dashboard.
     *
     * Only invitations matching the currently authenticated
     * user's email are returned.
     *
     * Expired invitations are automatically changed from
     * PENDING -> EXPIRED and are not returned.
     */

    @Transactional
    public List<WorkspaceInvitationResponse>
    getMyPendingInvitations() {

        User currentUser =
                currentUserService
                        .getCurrentUser();


        String email =
                currentUser
                        .getEmail()
                        .trim()
                        .toLowerCase();


        List<WorkspaceInvitation> invitations =
                invitationRepository
                        .findByEmailIgnoreCaseAndStatusOrderByCreatedAtDesc(
                                email,
                                InvitationStatus.PENDING
                        );


        List<WorkspaceInvitationResponse> responses =
                new ArrayList<>();


        LocalDateTime now =
                LocalDateTime.now();


        for (
                WorkspaceInvitation invitation :
                invitations
        ) {

            /*
             * Skip invitations whose workspace was
             * deleted.
             */
            if (
                    invitation.getWorkspace() ==
                            null ||
                            invitation
                                    .getWorkspace()
                                    .isDeleted()
            ) {

                continue;
            }


            /*
             * Expire old invitations.
             */
            if (
                    invitation.getExpiryDate() !=
                            null &&
                            invitation
                                    .getExpiryDate()
                                    .isBefore(
                                            now
                                    )
            ) {

                invitation.setStatus(
                        InvitationStatus.EXPIRED
                );

                invitationRepository.save(
                        invitation
                );

                continue;
            }


            responses.add(
                    invitationMapper
                            .toResponse(
                                    invitation
                            )
            );
        }


        return responses;
    }


    /*
     * =========================================================
     * GET INVITATION BY TOKEN
     * =========================================================
     */

    @Transactional
    public WorkspaceInvitationResponse
    getInvitationByToken(
            String token
    ) {

        User currentUser =
                currentUserService
                        .getCurrentUser();


        WorkspaceInvitation invitation =
                getInvitation(
                        token
                );


        validatePendingInvitation(
                invitation
        );


        validateInvitationOwner(
                invitation,
                currentUser
        );


        return invitationMapper
                .toResponse(
                        invitation
                );
    }


    /*
     * =========================================================
     * ACCEPT INVITATION USING TOKEN
     * =========================================================
     */

    @Transactional
    public void acceptInvitation(
            String token
    ) {

        User currentUser =
                currentUserService
                        .getCurrentUser();


        WorkspaceInvitation invitation =
                getInvitation(
                        token
                );


        acceptInvitationInternal(
                invitation,
                currentUser
        );
    }


    /*
     * =========================================================
     * ACCEPT INVITATION FROM DASHBOARD
     * =========================================================
     */

    @Transactional
    public void acceptInvitationInApp(
            Long invitationId
    ) {

        User currentUser =
                currentUserService
                        .getCurrentUser();


        WorkspaceInvitation invitation =
                getInvitationById(
                        invitationId
                );


        acceptInvitationInternal(
                invitation,
                currentUser
        );
    }


    /*
     * =========================================================
     * REJECT INVITATION USING TOKEN
     * =========================================================
     */

    @Transactional
    public void rejectInvitation(
            String token
    ) {

        User currentUser =
                currentUserService
                        .getCurrentUser();


        WorkspaceInvitation invitation =
                getInvitation(
                        token
                );


        rejectInvitationInternal(
                invitation,
                currentUser
        );
    }


    /*
     * =========================================================
     * REJECT INVITATION FROM DASHBOARD
     * =========================================================
     */

    @Transactional
    public void rejectInvitationInApp(
            Long invitationId
    ) {

        User currentUser =
                currentUserService
                        .getCurrentUser();


        WorkspaceInvitation invitation =
                getInvitationById(
                        invitationId
                );


        rejectInvitationInternal(
                invitation,
                currentUser
        );
    }


    /*
     * =========================================================
     * RESEND INVITATION
     * =========================================================
     */

    @Transactional
    public WorkspaceInvitationResponse
    resendInvitation(
            Long workspaceId,
            Long invitationId
    ) {

        User currentUser =
                currentUserService
                        .getCurrentUser();


        Workspace workspace =
                getActiveWorkspace(
                        workspaceId
                );


        permissionService
                .requireAdminOrOwner(
                        workspace,
                        currentUser
                );


        WorkspaceInvitation invitation =
                invitationRepository
                        .findById(
                                invitationId
                        )
                        .orElseThrow(
                                () ->
                                        new ResourceNotFoundException(
                                                "Invitation not found"
                                        )
                        );


        /*
         * Protect against cross-workspace invitation IDs.
         */
        if (
                invitation.getWorkspace() ==
                        null ||
                        !invitation
                                .getWorkspace()
                                .getId()
                                .equals(
                                        workspace.getId()
                                )
        ) {

            throw new ResourceNotFoundException(
                    "Invitation not found"
            );
        }


        /*
         * Only pending invitations can be resent.
         */
        if (
                invitation.getStatus()
                        != InvitationStatus.PENDING
        ) {

            throw new IllegalArgumentException(
                    "Only pending invitations can be resent"
            );
        }


        String newToken =
                generateSecureToken();


        invitation.setToken(
                newToken
        );


        invitation.setExpiryDate(
                LocalDateTime
                        .now()
                        .plusHours(24)
        );


        invitationRepository.save(
                invitation
        );


        emailService
                .sendWorkspaceInvitationEmail(
                        invitation.getEmail(),
                        workspace.getName(),
                        newToken
                );


        activityLogService
                .logActivity(
                        "WORKSPACE_INVITATION_RESENT",
                        "WORKSPACE",
                        workspace.getId(),
                        currentUser.getEmail(),
                        "Resent workspace invitation to "
                                + invitation.getEmail()
                );


        return invitationMapper
                .toResponse(
                        invitation
                );
    }


    /*
     * =========================================================
     * CANCEL INVITATION
     * =========================================================
     */

    @Transactional
    public void cancelInvitation(
            Long workspaceId,
            Long invitationId
    ) {

        User currentUser =
                currentUserService
                        .getCurrentUser();


        Workspace workspace =
                getActiveWorkspace(
                        workspaceId
                );


        permissionService
                .requireAdminOrOwner(
                        workspace,
                        currentUser
                );


        WorkspaceInvitation invitation =
                invitationRepository
                        .findById(
                                invitationId
                        )
                        .orElseThrow(
                                () ->
                                        new ResourceNotFoundException(
                                                "Invitation not found"
                                        )
                        );


        /*
         * Protect against cross-workspace invitation IDs.
         */
        if (
                invitation.getWorkspace() ==
                        null ||
                        !invitation
                                .getWorkspace()
                                .getId()
                                .equals(
                                        workspace.getId()
                                )
        ) {

            throw new ResourceNotFoundException(
                    "Invitation not found"
            );
        }


        if (
                invitation.getStatus()
                        != InvitationStatus.PENDING
        ) {

            throw new IllegalArgumentException(
                    "Only pending invitations can be cancelled"
            );
        }


        String invitedEmail =
                invitation.getEmail();


        /*
         * Deleting the pending invitation makes the
         * email token and dashboard invitation
         * immediately unusable.
         */
        invitationRepository.delete(
                invitation
        );


        activityLogService
                .logActivity(
                        "WORKSPACE_INVITATION_CANCELLED",
                        "WORKSPACE",
                        workspace.getId(),
                        currentUser.getEmail(),
                        "Cancelled workspace invitation for "
                                + invitedEmail
                );
    }


    /*
     * =========================================================
     * INTERNAL ACCEPT
     * =========================================================
     *
     * Shared by:
     *
     * - email token acceptance
     * - dashboard acceptance
     *
     * This prevents duplicated business logic.
     */

    private void acceptInvitationInternal(
            WorkspaceInvitation invitation,
            User currentUser
    ) {

        validatePendingInvitation(
                invitation
        );


        validateInvitationOwner(
                invitation,
                currentUser
        );


        boolean alreadyMember =
                memberRepository
                        .existsByWorkspaceAndUser(
                                invitation.getWorkspace(),
                                currentUser
                        );


        if (alreadyMember) {

            throw new IllegalArgumentException(
                    "You are already a workspace member"
            );
        }


        WorkspaceMember member =
                WorkspaceMember
                        .builder()
                        .workspace(
                                invitation.getWorkspace()
                        )
                        .user(
                                currentUser
                        )
                        .role(
                                invitation.getRole()
                        )
                        .build();


        memberRepository.save(
                member
        );


        invitation.setStatus(
                InvitationStatus.ACCEPTED
        );


        invitationRepository.save(
                invitation
        );


        activityLogService
                .logActivity(
                        "WORKSPACE_INVITATION_ACCEPTED",
                        "WORKSPACE",
                        invitation
                                .getWorkspace()
                                .getId(),
                        currentUser.getEmail(),
                        currentUser.getEmail()
                                + " joined the workspace"
                );
    }


    /*
     * =========================================================
     * INTERNAL REJECT
     * =========================================================
     */

    private void rejectInvitationInternal(
            WorkspaceInvitation invitation,
            User currentUser
    ) {

        validatePendingInvitation(
                invitation
        );


        validateInvitationOwner(
                invitation,
                currentUser
        );


        invitation.setStatus(
                InvitationStatus.REJECTED
        );


        invitationRepository.save(
                invitation
        );
    }


    /*
     * =========================================================
     * GET INVITATION BY TOKEN
     * =========================================================
     */

    private WorkspaceInvitation getInvitation(
            String token
    ) {

        if (
                token == null ||
                        token.isBlank()
        ) {

            throw new ResourceNotFoundException(
                    "Invitation not found"
            );
        }


        return invitationRepository
                .findByToken(
                        token
                )
                .orElseThrow(
                        () ->
                                new ResourceNotFoundException(
                                        "Invitation not found"
                                )
                );
    }


    /*
     * =========================================================
     * GET INVITATION BY ID
     * =========================================================
     */

    private WorkspaceInvitation getInvitationById(
            Long invitationId
    ) {

        if (invitationId == null) {

            throw new ResourceNotFoundException(
                    "Invitation not found"
            );
        }


        return invitationRepository
                .findById(
                        invitationId
                )
                .orElseThrow(
                        () ->
                                new ResourceNotFoundException(
                                        "Invitation not found"
                                )
                );
    }


    /*
     * =========================================================
     * VALIDATE INVITATION OWNER
     * =========================================================
     */

    private void validateInvitationOwner(
            WorkspaceInvitation invitation,
            User currentUser
    ) {

        if (
                invitation.getEmail() ==
                        null ||
                        currentUser.getEmail() ==
                                null ||
                        !invitation
                                .getEmail()
                                .equalsIgnoreCase(
                                        currentUser.getEmail()
                                )
        ) {

            throw new IllegalArgumentException(
                    "This invitation does not belong to your account"
            );
        }
    }


    /*
     * =========================================================
     * VALIDATE PENDING INVITATION
     * =========================================================
     */

    private void validatePendingInvitation(
            WorkspaceInvitation invitation
    ) {

        if (
                invitation.getStatus()
                        != InvitationStatus.PENDING
        ) {

            throw new IllegalArgumentException(
                    "Invitation is no longer active"
            );
        }


        if (
                invitation.getExpiryDate() !=
                        null &&
                        invitation
                                .getExpiryDate()
                                .isBefore(
                                        LocalDateTime.now()
                                )
        ) {

            invitation.setStatus(
                    InvitationStatus.EXPIRED
            );


            invitationRepository.save(
                    invitation
            );


            throw new IllegalArgumentException(
                    "Invitation has expired"
            );
        }


        if (
                invitation.getWorkspace() ==
                        null ||
                        invitation
                                .getWorkspace()
                                .isDeleted()
        ) {

            throw new IllegalArgumentException(
                    "Workspace is no longer available"
            );
        }
    }


    /*
     * =========================================================
     * GET ACTIVE WORKSPACE
     * =========================================================
     */

    private Workspace getActiveWorkspace(
            Long workspaceId
    ) {

        Workspace workspace =
                workspaceRepository
                        .findById(
                                workspaceId
                        )
                        .orElseThrow(
                                () ->
                                        new ResourceNotFoundException(
                                                "Workspace not found"
                                        )
                        );


        if (
                workspace.isDeleted()
        ) {

            throw new ResourceNotFoundException(
                    "Workspace not found"
            );
        }


        return workspace;
    }


    /*
     * =========================================================
     * GENERATE SECURE TOKEN
     * =========================================================
     */

    private String generateSecureToken() {

        SecureRandom secureRandom =
                new SecureRandom();


        byte[] bytes =
                new byte[32];


        secureRandom.nextBytes(
                bytes
        );


        return Base64
                .getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        bytes
                );
    }

}