package com.jira.jiraclone.service;


import com.jira.jiraclone.dto.*;
import com.jira.jiraclone.entity.*;
import com.jira.jiraclone.exception.ResourceNotFoundException;
import com.jira.jiraclone.mapper.WorkspaceMemberMapper;
import com.jira.jiraclone.repository.*;
import com.jira.jiraclone.util.ActivityActions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkspaceMemberService {

    private final WorkspaceRepository workspaceRepository;

    private final WorkspaceMemberRepository memberRepository;

    private final UserRepository userRepository;

    private final CurrentUserService currentUserService;

    private final WorkspacePermissionService permissionService;

    private final WorkspaceMemberMapper memberMapper;

    private final ActivityLogService activityLogService;

    public List<WorkspaceMemberResponse> getMembers(
            Long workspaceId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Workspace workspace =
                getActiveWorkspace(workspaceId);

        permissionService.getMembership(
                workspace,
                currentUser
        );

        return memberRepository
                .findByWorkspace(workspace)
                .stream()
                .map(memberMapper::toResponse)
                .toList();
    }

    @Transactional
    public WorkspaceMemberResponse updateMemberRole(
            Long workspaceId,
            Long userId,
            UpdateWorkspaceMemberRoleRequest request
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Workspace workspace =
                getActiveWorkspace(workspaceId);

        permissionService.requireOwner(
                workspace,
                currentUser
        );

        if (request.getRole() == WorkspaceRole.OWNER) {

            throw new IllegalArgumentException(
                    "Use ownership transfer to assign OWNER role"
            );
        }

        User targetUser =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        WorkspaceMember member =
                memberRepository
                        .findByWorkspaceAndUser(
                                workspace,
                                targetUser
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Workspace member not found"
                                ));

        if (member.getRole() == WorkspaceRole.OWNER) {

            throw new IllegalArgumentException(
                    "Owner role cannot be changed"
            );
        }

        member.setRole(request.getRole());

        memberRepository.save(member);

        activityLogService.logActivity(
                ActivityActions
                        .WORKSPACE_MEMBER_ROLE_UPDATED,
                "WORKSPACE",
                workspace.getId(),
                currentUser.getEmail(),
                "Updated role for "
                        + targetUser.getEmail()
                        + " to "
                        + request.getRole()
        );

        return memberMapper.toResponse(member);
    }

    @Transactional
    public void removeMember(
            Long workspaceId,
            Long userId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Workspace workspace =
                getActiveWorkspace(workspaceId);

        /*
         * OWNER and ADMIN can enter this operation.
         */
        WorkspaceMember currentMembership =
                permissionService.getMembership(
                        workspace,
                        currentUser
                );

        WorkspaceRole currentUserRole =
                currentMembership.getRole();

        if (currentUserRole != WorkspaceRole.OWNER &&
                currentUserRole != WorkspaceRole.ADMIN) {

            throw new IllegalArgumentException(
                    "You do not have permission to remove workspace members"
            );
        }

        User targetUser =
                userRepository
                        .findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                )
                        );

        WorkspaceMember targetMembership =
                memberRepository
                        .findByWorkspaceAndUser(
                                workspace,
                                targetUser
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Workspace member not found"
                                )
                        );

        WorkspaceRole targetRole =
                targetMembership.getRole();

        /*
         * Nobody can remove the OWNER.
         */
        if (targetRole == WorkspaceRole.OWNER) {

            throw new IllegalArgumentException(
                    "Workspace owner cannot be removed"
            );
        }

        /*
         * ADMIN cannot remove another ADMIN.
         *
         * Only OWNER can remove ADMIN users.
         */
        if (currentUserRole == WorkspaceRole.ADMIN &&
                targetRole == WorkspaceRole.ADMIN) {

            throw new IllegalArgumentException(
                    "Only workspace owner can remove an admin"
            );
        }

        memberRepository.delete(
                targetMembership
        );

        activityLogService.logActivity(
                ActivityActions
                        .WORKSPACE_MEMBER_REMOVED,
                "WORKSPACE",
                workspace.getId(),
                currentUser.getEmail(),
                "Removed "
                        + targetUser.getEmail()
                        + " from workspace"
        );
    }

    private Workspace getActiveWorkspace(
            Long workspaceId
    ) {

        Workspace workspace =
                workspaceRepository
                        .findById(workspaceId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Workspace not found"
                                ));

        if (workspace.isDeleted()) {

            throw new ResourceNotFoundException(
                    "Workspace not found"
            );
        }

        return workspace;
    }
}
