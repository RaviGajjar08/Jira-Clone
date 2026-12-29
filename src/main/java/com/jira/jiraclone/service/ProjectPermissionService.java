package com.jira.jiraclone.service;

import com.jira.jiraclone.entity.*;
import com.jira.jiraclone.exception.WorkspaceAccessDeniedException;
import com.jira.jiraclone.repository.ProjectMemberRepository;
import com.jira.jiraclone.repository.WorkspaceMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProjectPermissionService {

    private final ProjectMemberRepository
            projectMemberRepository;

    private final WorkspaceMemberRepository
            workspaceMemberRepository;

    public ProjectMember getProjectMembership(
            Project project,
            User user
    ) {

        return projectMemberRepository
                .findByProjectAndUser(
                        project,
                        user
                )
                .orElseThrow(() ->
                        new WorkspaceAccessDeniedException(
                                "You are not a project member"
                        )
                );
    }

    public boolean isProjectMember(
            Project project,
            User user
    ) {

        return projectMemberRepository
                .existsByProjectAndUser(
                        project,
                        user
                );
    }

    public boolean isWorkspaceMember(
            Project project,
            User user
    ) {

        return workspaceMemberRepository
                .findByWorkspaceAndUser(
                        project.getWorkspace(),
                        user
                )
                .isPresent();
    }

    public boolean isWorkspaceAdminOrOwner(
            Project project,
            User user
    ) {

        return workspaceMemberRepository
                .findByWorkspaceAndUser(
                        project.getWorkspace(),
                        user
                )
                .map(member ->
                        member.getRole()
                                == WorkspaceRole.OWNER
                                ||
                                member.getRole()
                                        == WorkspaceRole.ADMIN
                )
                .orElse(false);
    }

    public void requireProjectAccess(
            Project project,
            User user
    ) {

        if (isWorkspaceAdminOrOwner(
                project,
                user
        )) {
            return;
        }

        if (isProjectMember(
                project,
                user
        )) {
            return;
        }

        if (project.getVisibility()
                == ProjectVisibility.WORKSPACE
                && isWorkspaceMember(
                project,
                user
        )) {
            return;
        }

        throw new WorkspaceAccessDeniedException(
                "You do not have access to this project"
        );
    }

    public void requireProjectAdmin(
            Project project,
            User user
    ) {

        ProjectMember membership =
                getProjectMembership(
                        project,
                        user
                );

        if (membership.getRole()
                != ProjectRole.PROJECT_ADMIN) {

            throw new WorkspaceAccessDeniedException(
                    "Project admin permission required"
            );
        }
    }

    public void requireProjectManagementPermission(
            Project project,
            User user
    ) {

        if (isWorkspaceAdminOrOwner(
                project,
                user
        )) {
            return;
        }

        requireProjectAdmin(
                project,
                user
        );
    }

    public boolean isWorkspaceAdminOrOwner(
            Workspace workspace,
            User user
    ) {

        return workspaceMemberRepository
                .findByWorkspaceAndUser(
                        workspace,
                        user
                )
                .map(member ->
                        member.getRole() == WorkspaceRole.OWNER
                                || member.getRole() == WorkspaceRole.ADMIN
                )
                .orElse(false);
    }

    public boolean hasProjectAccess(
            Project project,
            User user
    ) {

        try {

            requireProjectAccess(
                    project,
                    user
            );

            return true;

        } catch (Exception ex) {

            return false;
        }
    }

    public ProjectRole getEffectiveRole(
            Project project,
            User user
    ) {

        if (isWorkspaceAdminOrOwner(
                project,
                user
        )) {

            return ProjectRole.PROJECT_ADMIN;
        }

        return projectMemberRepository
                .findByProjectAndUser(
                        project,
                        user
                )
                .map(ProjectMember::getRole)
                .orElseGet(() -> {

                    if (project.getVisibility()
                            == ProjectVisibility.WORKSPACE
                            && isWorkspaceMember(
                            project,
                            user
                    )) {

                        return ProjectRole.VIEWER;
                    }

                    throw new WorkspaceAccessDeniedException(
                            "You do not have access to this project"
                    );
                });
    }

    public void requireIssueCreatePermission(
            Project project,
            User user
    ) {

        ProjectRole role =
                getEffectiveRole(
                        project,
                        user
                );

        if (role != ProjectRole.PROJECT_ADMIN
                && role != ProjectRole.DEVELOPER) {

            throw new WorkspaceAccessDeniedException(
                    "You do not have permission to create issues"
            );
        }
    }

    public void requireIssueEditPermission(
            Project project,
            User user
    ) {

        ProjectRole role =
                getEffectiveRole(
                        project,
                        user
                );

        if (role != ProjectRole.PROJECT_ADMIN
                && role != ProjectRole.DEVELOPER) {

            throw new WorkspaceAccessDeniedException(
                    "You do not have permission to edit issues"
            );
        }
    }

    public void requireIssueAssignPermission(
            Project project,
            User user
    ) {

        ProjectRole role =
                getEffectiveRole(
                        project,
                        user
                );

        if (role != ProjectRole.PROJECT_ADMIN
                && role != ProjectRole.DEVELOPER) {

            throw new WorkspaceAccessDeniedException(
                    "You do not have permission to assign issues"
            );
        }
    }

    public void requireIssueTransitionPermission(
            Project project,
            User user
    ) {

        ProjectRole role =
                getEffectiveRole(
                        project,
                        user
                );

        if (role != ProjectRole.PROJECT_ADMIN
                && role != ProjectRole.DEVELOPER) {

            throw new WorkspaceAccessDeniedException(
                    "You do not have permission to change issue status"
            );
        }
    }

    public void requireIssueDeletePermission(
            Project project,
            User user
    ) {

        ProjectRole role =
                getEffectiveRole(
                        project,
                        user
                );

        if (role != ProjectRole.PROJECT_ADMIN) {

            throw new WorkspaceAccessDeniedException(
                    "Only project admins can delete issues"
            );
        }
    }
}