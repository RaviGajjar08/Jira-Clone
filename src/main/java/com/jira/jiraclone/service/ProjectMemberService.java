package com.jira.jiraclone.service;


import com.jira.jiraclone.dto.*;
import com.jira.jiraclone.entity.*;
import com.jira.jiraclone.exception.ResourceNotFoundException;
import com.jira.jiraclone.exception.WorkspaceOperationException;
import com.jira.jiraclone.mapper.ProjectMemberMapper;
import com.jira.jiraclone.mapper.WorkspaceMemberMapper;
import com.jira.jiraclone.repository.*;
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
public class ProjectMemberService {

    private final ProjectMemberRepository
            projectMemberRepository;

    private final WorkspaceMemberRepository
            workspaceMemberRepository;

    private final UserRepository
            userRepository;

    private final ProjectService
            projectService;

    private final CurrentUserService
            currentUserService;

    private final ProjectPermissionService
            projectPermissionService;

    private final ProjectMemberMapper
            projectMemberMapper;

    private final ActivityLogService
            activityLogService;

    private final WorkspaceMemberMapper
            workspaceMemberMapper;

    @Transactional
    public ProjectMemberResponse addMember(
            Long projectId,
            AddProjectMemberRequest request
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Project project =
                projectService.getActiveProject(
                        projectId
                );

        projectPermissionService
                .requireProjectManagementPermission(
                        project,
                        currentUser
                );

        User targetUser =
                userRepository
                        .findById(request.getUserId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                )
                        );

        boolean workspaceMember =
                workspaceMemberRepository
                        .findByWorkspaceAndUser(
                                project.getWorkspace(),
                                targetUser
                        )
                        .isPresent();

        if (!workspaceMember) {

            throw new WorkspaceOperationException(
                    "User must be a workspace member before being added to the project"
            );
        }

        if (projectMemberRepository
                .existsByProjectAndUser(
                        project,
                        targetUser
                )) {

            throw new WorkspaceOperationException(
                    "User is already a project member"
            );
        }

        ProjectMember member =
                ProjectMember.builder()
                        .project(project)
                        .user(targetUser)
                        .role(request.getRole())
                        .build();

        projectMemberRepository.save(member);

        activityLogService.logActivity(
                ActivityActions.PROJECT_MEMBER_ADDED,
                "PROJECT",
                project.getId(),
                currentUser.getEmail(),
                "Added "
                        + targetUser.getEmail()
                        + " as "
                        + request.getRole()
        );

        return projectMemberMapper
                .toResponse(member);
    }

    public List<ProjectMemberResponse> getMembers(
            Long projectId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Project project =
                projectService.getActiveProject(
                        projectId
                );

        projectPermissionService
                .requireProjectAccess(
                        project,
                        currentUser
                );

        return projectMemberRepository
                .findByProject(project)
                .stream()
                .map(
                        projectMemberMapper::toResponse
                )
                .toList();
    }

    @Transactional
    public ProjectMemberResponse updateMemberRole(
            Long projectId,
            Long userId,
            UpdateProjectMemberRoleRequest request
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Project project =
                projectService.getActiveProject(
                        projectId
                );

        projectPermissionService
                .requireProjectManagementPermission(
                        project,
                        currentUser
                );

        User targetUser =
                userRepository
                        .findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                )
                        );

        ProjectMember member =
                projectMemberRepository
                        .findByProjectAndUser(
                                project,
                                targetUser
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project member not found"
                                )
                        );

        protectLastProjectAdmin(
                project,
                member,
                request.getRole()
        );

        member.setRole(
                request.getRole()
        );

        projectMemberRepository.save(member);

        activityLogService.logActivity(
                ActivityActions
                        .PROJECT_MEMBER_ROLE_UPDATED,
                "PROJECT",
                project.getId(),
                currentUser.getEmail(),
                "Changed "
                        + targetUser.getEmail()
                        + " role to "
                        + request.getRole()
        );

        return projectMemberMapper
                .toResponse(member);
    }

    @Transactional
    public void removeMember(
            Long projectId,
            Long userId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Project project =
                projectService.getActiveProject(
                        projectId
                );

        projectPermissionService
                .requireProjectManagementPermission(
                        project,
                        currentUser
                );

        User targetUser =
                userRepository
                        .findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                )
                        );

        ProjectMember member =
                projectMemberRepository
                        .findByProjectAndUser(
                                project,
                                targetUser
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project member not found"
                                )
                        );

        protectLastProjectAdmin(
                project,
                member,
                null
        );

        projectMemberRepository.delete(member);

        activityLogService.logActivity(
                ActivityActions.PROJECT_MEMBER_REMOVED,
                "PROJECT",
                project.getId(),
                currentUser.getEmail(),
                "Removed "
                        + targetUser.getEmail()
                        + " from project"
        );
    }

    @Transactional
    public void leaveProject(
            Long projectId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Project project =
                projectService.getActiveProject(
                        projectId
                );

        ProjectMember membership =
                projectMemberRepository
                        .findByProjectAndUser(
                                project,
                                currentUser
                        )
                        .orElseThrow(() ->
                                new WorkspaceOperationException(
                                        "You are not an explicit project member"
                                )
                        );

        protectLastProjectAdmin(
                project,
                membership,
                null
        );

        projectMemberRepository.delete(
                membership
        );

        activityLogService.logActivity(
                ActivityActions.PROJECT_MEMBER_LEFT,
                "PROJECT",
                project.getId(),
                currentUser.getEmail(),
                currentUser.getEmail()
                        + " left the project"
        );
    }

    private void protectLastProjectAdmin(
            Project project,
            ProjectMember member,
            ProjectRole newRole
    ) {

        if (member.getRole()
                != ProjectRole.PROJECT_ADMIN) {
            return;
        }

        if (newRole
                == ProjectRole.PROJECT_ADMIN) {
            return;
        }

        long adminCount =
                projectMemberRepository
                        .countByProjectAndRole(
                                project,
                                ProjectRole.PROJECT_ADMIN
                        );

        if (adminCount <= 1) {

            throw new WorkspaceOperationException(
                    "Project must have at least one project admin"
            );
        }
    }

    public PagedResponse<WorkspaceMemberResponse>
    searchAvailableMembers(
            Long projectId,
            String keyword,
            Pageable pageable
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Project project =
                projectService.getActiveProject(
                        projectId
                );

        projectPermissionService
                .requireProjectManagementPermission(
                        project,
                        currentUser
                );

        Page<WorkspaceMember> page =
                projectMemberRepository
                        .searchAvailableMembers(
                                project.getWorkspace(),
                                project,
                                keyword.trim(),
                                pageable
                        );

        List<WorkspaceMemberResponse> content =
                page.getContent()
                        .stream()
                        .map(
                                workspaceMemberMapper::toResponse
                        )
                        .toList();

        return PagedResponse
                .<WorkspaceMemberResponse>builder()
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
}