package com.jira.jiraclone.service;

import com.jira.jiraclone.dto.CreateWorkspaceRequest;
import com.jira.jiraclone.dto.UpdateWorkspaceRequest;
import com.jira.jiraclone.dto.WorkspaceResponse;
import com.jira.jiraclone.entity.User;
import com.jira.jiraclone.entity.Workspace;
import com.jira.jiraclone.entity.WorkspaceMember;
import com.jira.jiraclone.entity.WorkspaceRole;
import com.jira.jiraclone.exception.ResourceNotFoundException;
import com.jira.jiraclone.mapper.WorkspaceMapper;
import com.jira.jiraclone.repository.UserRepository;
import com.jira.jiraclone.repository.WorkspaceMemberRepository;
import com.jira.jiraclone.repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;

    private final WorkspaceMemberRepository memberRepository;

    private final UserRepository userRepository;

    private final WorkspaceMapper workspaceMapper;

    private final CurrentUserService currentUserService;

    private final WorkspacePermissionService permissionService;


    // =========================================
    // CREATE WORKSPACE
    // =========================================

    @Transactional
    public WorkspaceResponse createWorkspace(
            CreateWorkspaceRequest request,
            Authentication authentication
    ) {

        User owner =
                userRepository
                        .findByEmailAndDeletedFalse(
                                authentication.getName()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                )
                        );

        Workspace workspace =
                Workspace.builder()
                        .name(request.getName())
                        .description(request.getDescription())
                        .deleted(false)
                        .build();

        workspaceRepository.save(workspace);

        WorkspaceMember member =
                WorkspaceMember.builder()
                        .workspace(workspace)
                        .user(owner)
                        .role(WorkspaceRole.OWNER)
                        .build();

        memberRepository.save(member);

        return workspaceMapper.toResponse(
                workspace,
                WorkspaceRole.OWNER
        );
    }


    // =========================================
    // GET WORKSPACE
    // =========================================

    @Transactional(readOnly = true)
    public WorkspaceResponse getWorkspace(Long id) {

        User currentUser =
                currentUserService.getCurrentUser();

        Workspace workspace =
                getActiveWorkspace(id);

        WorkspaceMember membership =
                getMembership(
                        workspace,
                        currentUser
                );

        return workspaceMapper.toResponse(
                workspace,
                membership.getRole()
        );
    }


    // =========================================
    // UPDATE WORKSPACE
    // =========================================

    @Transactional
    public WorkspaceResponse updateWorkspace(
            Long id,
            UpdateWorkspaceRequest request
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Workspace workspace =
                getActiveWorkspace(id);

        permissionService.requireAdminOrOwner(
                workspace,
                currentUser
        );

        WorkspaceMember membership =
                getMembership(
                        workspace,
                        currentUser
                );

        workspace.setName(
                request.getName()
        );

        workspace.setDescription(
                request.getDescription()
        );

        workspaceRepository.save(workspace);

        return workspaceMapper.toResponse(
                workspace,
                membership.getRole()
        );
    }


    // =========================================
    // DELETE WORKSPACE
    // =========================================

    @Transactional
    public void deleteWorkspace(Long id) {

        User currentUser =
                currentUserService.getCurrentUser();

        Workspace workspace =
                getActiveWorkspace(id);

        permissionService.requireOwner(
                workspace,
                currentUser
        );

        workspace.setDeleted(true);

        workspaceRepository.save(workspace);
    }


    // =========================================
    // GET MY WORKSPACES
    // =========================================

    @Transactional(readOnly = true)
    public List<WorkspaceResponse> getMyWorkspaces() {

        User currentUser =
                currentUserService.getCurrentUser();

        /*
         * We map from WorkspaceMember rather than first
         * converting everything to Workspace.
         *
         * This is important because the membership already
         * contains the current user's role.
         */
        return memberRepository
                .findByUser(currentUser)
                .stream()
                .filter(member ->
                        member.getWorkspace() != null
                )
                .filter(member ->
                        !member
                                .getWorkspace()
                                .isDeleted()
                )
                .map(member ->
                        workspaceMapper.toResponse(
                                member.getWorkspace(),
                                member.getRole()
                        )
                )
                .toList();
    }


    // =========================================
    // PRIVATE HELPERS
    // =========================================

    private Workspace getActiveWorkspace(
            Long workspaceId
    ) {

        Workspace workspace =
                workspaceRepository
                        .findById(workspaceId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Workspace not found"
                                )
                        );

        if (workspace.isDeleted()) {

            throw new ResourceNotFoundException(
                    "Workspace not found"
            );
        }

        return workspace;
    }


    private WorkspaceMember getMembership(
            Workspace workspace,
            User user
    ) {

        return memberRepository
                .findByWorkspaceAndUser(
                        workspace,
                        user
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Workspace not found"
                        )
                );
    }
}