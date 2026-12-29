package com.jira.jiraclone.service;



import com.jira.jiraclone.dto.*;
import com.jira.jiraclone.entity.*;
import com.jira.jiraclone.exception.ResourceNotFoundException;
import com.jira.jiraclone.exception.WorkspaceOperationException;
import com.jira.jiraclone.mapper.ProjectMapper;
import com.jira.jiraclone.repository.*;
import com.jira.jiraclone.response.PagedResponse;
import com.jira.jiraclone.util.ActivityActions;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.jira.jiraclone.specification.ProjectSpecification;
import org.springframework.data.jpa.domain.Specification;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository
            projectRepository;

    private final ProjectMemberRepository
            projectMemberRepository;

    private final WorkspaceRepository
            workspaceRepository;

    private final CurrentUserService
            currentUserService;

    private final WorkspacePermissionService
            workspacePermissionService;

    private final ProjectPermissionService
            projectPermissionService;

    private final ProjectMapper
            projectMapper;

    private final ActivityLogService
            activityLogService;

    @Transactional
    public ProjectResponse createProject(
            Long workspaceId,
            CreateProjectRequest request
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Workspace workspace =
                getActiveWorkspace(workspaceId);

        workspacePermissionService
                .requireAdminOrOwner(
                        workspace,
                        currentUser
                );

        String normalizedKey =
                request.getKey()
                        .trim()
                        .toUpperCase(
                                Locale.ROOT
                        );

        boolean keyExists =
                projectRepository
                        .existsByWorkspaceAndKeyIgnoreCaseAndStatusNot(
                                workspace,
                                normalizedKey,
                                ProjectStatus.DELETED
                        );

        if (keyExists) {

            throw new WorkspaceOperationException(
                    "Project key already exists in this workspace"
            );
        }

        Project project =
                Project.builder()
                        .name(
                                request.getName().trim()
                        )
                        .key(normalizedKey)
                        .description(
                                request.getDescription()
                        )
                        .visibility(
                                request.getVisibility()
                        )
                        .workspace(workspace)
                        .status(ProjectStatus.ACTIVE)
                        .build();

        projectRepository.save(project);

        ProjectMember projectAdmin =
                ProjectMember.builder()
                        .project(project)
                        .user(currentUser)
                        .role(
                                ProjectRole.PROJECT_ADMIN
                        )
                        .build();

        projectMemberRepository.save(
                projectAdmin
        );

        activityLogService.logActivity(
                ActivityActions.PROJECT_CREATED,
                "PROJECT",
                project.getId(),
                currentUser.getEmail(),
                "Created project "
                        + project.getName()
                        + " ("
                        + project.getKey()
                        + ")"
        );

        return projectMapper.toResponse(
                project,
                ProjectRole.PROJECT_ADMIN
        );
    }

    public ProjectResponse getProject(
            Long projectId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Project project =
                getActiveProject(projectId);

        projectPermissionService
                .requireProjectAccess(
                        project,
                        currentUser
                );

        ProjectRole role =
                getEffectiveProjectRole(
                        project,
                        currentUser
                );

        return projectMapper.toResponse(
                project,
                role
        );
    }

    @Transactional
    public ProjectResponse updateProject(
            Long projectId,
            UpdateProjectRequest request
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Project project =
                getActiveProject(projectId);

        projectPermissionService
                .requireProjectManagementPermission(
                        project,
                        currentUser
                );

        // Save old visibility before updating
        ProjectVisibility oldVisibility =
                project.getVisibility();

        project.setName(
                request.getName().trim()
        );

        project.setDescription(
                request.getDescription()
        );

        project.setVisibility(
                request.getVisibility()
        );

        projectRepository.save(project);

        activityLogService.logActivity(
                ActivityActions.PROJECT_UPDATED,
                "PROJECT",
                project.getId(),
                currentUser.getEmail(),
                "Updated project "
                        + project.getKey()
        );

        // Log visibility change separately
        if (oldVisibility != request.getVisibility()) {

            activityLogService.logActivity(
                    ActivityActions.PROJECT_VISIBILITY_CHANGED,
                    "PROJECT",
                    project.getId(),
                    currentUser.getEmail(),
                    "Changed project visibility from "
                            + oldVisibility
                            + " to "
                            + request.getVisibility()
            );
        }

        ProjectRole role =
                getEffectiveProjectRole(
                        project,
                        currentUser
                );

        return projectMapper.toResponse(
                project,
                role
        );
    }

    @Transactional
    public void deleteProject(
            Long projectId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Project project =
                getActiveProject(projectId);

        projectPermissionService
                .requireProjectManagementPermission(
                        project,
                        currentUser
                );

        project.setStatus(ProjectStatus.DELETED);

        projectRepository.save(project);

        activityLogService.logActivity(
                ActivityActions.PROJECT_DELETED,
                "PROJECT",
                project.getId(),
                currentUser.getEmail(),
                "Deleted project "
                        + project.getKey()
        );
    }

    @Transactional
    public void archiveProject(
            Long projectId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Project project =
                getActiveProject(projectId);

        projectPermissionService
                .requireProjectManagementPermission(
                        project,
                        currentUser
                );

        if (project.getStatus()
                == ProjectStatus.ARCHIVED) {

            throw new WorkspaceOperationException(
                    "Project is already archived"
            );
        }

        project.setStatus(
                ProjectStatus.ARCHIVED
        );

        projectRepository.save(project);

        activityLogService.logActivity(
                ActivityActions.PROJECT_ARCHIVED,
                "PROJECT",
                project.getId(),
                currentUser.getEmail(),
                "Archived project "
                        + project.getKey()
        );
    }

    @Transactional
    public void restoreProject(
            Long projectId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Project project =
                projectRepository
                        .findById(projectId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project not found"
                                )
                        );

        projectPermissionService
                .requireProjectManagementPermission(
                        project,
                        currentUser
                );

        if (project.getStatus()
                != ProjectStatus.ARCHIVED) {

            throw new WorkspaceOperationException(
                    "Only archived projects can be restored"
            );
        }

        project.setStatus(
                ProjectStatus.ACTIVE
        );

        projectRepository.save(project);

        activityLogService.logActivity(
                ActivityActions.PROJECT_RESTORED,
                "PROJECT",
                project.getId(),
                currentUser.getEmail(),
                "Restored project "
                        + project.getKey()
        );
    }

    public PagedResponse<ProjectResponse>
    getWorkspaceProjects(
            Long workspaceId,
            Pageable pageable
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Workspace workspace =
                getActiveWorkspace(workspaceId);

        workspacePermissionService
                .getMembership(
                        workspace,
                        currentUser
                );

        Page<Project> page;

        if (projectPermissionService
                .isWorkspaceAdminOrOwner(
                        workspace,
                        currentUser
                )) {

            page = projectRepository
                    .findByWorkspaceAndStatusNot(
                            workspace,
                            ProjectStatus.DELETED,
                            pageable
                    );

        } else {

            page = projectRepository
                    .findAccessibleProjects(
                            workspace,
                            currentUser,
                            pageable
                    );
        }

        List<ProjectResponse> content =
                page.getContent()
                        .stream()
                        .map(project ->
                                projectMapper.toResponse(
                                        project,
                                        getEffectiveProjectRole(
                                                project,
                                                currentUser
                                        )
                                )
                        )
                        .toList();

        return toPagedResponse(
                page,
                content
        );


    }

    public PagedResponse<ProjectResponse>
    getMyProjects(
            Pageable pageable
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Page<ProjectMember> page =
                projectMemberRepository.findByUserAndProjectStatusNot(
                        currentUser,
                        ProjectStatus.DELETED,
                        pageable
                );

        List<ProjectResponse> content =
                page.getContent()
                        .stream()
                        .map(member ->
                                projectMapper.toResponse(
                                        member.getProject(),
                                        member.getRole()
                                )
                        )
                        .toList();

        return PagedResponse
                .<ProjectResponse>builder()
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

    public Project getActiveProject(
            Long projectId
    ) {

        return projectRepository
                .findByIdAndStatusNot(
                        projectId,
                        ProjectStatus.DELETED
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found"
                        )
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
                                )
                        );

        if (workspace.isDeleted()) {

            throw new ResourceNotFoundException(
                    "Workspace not found"
            );
        }

        return workspace;
    }

    private ProjectRole getEffectiveProjectRole(
            Project project,
            User user
    ) {

        return projectMemberRepository
                .findByProjectAndUser(
                        project,
                        user
                )
                .map(ProjectMember::getRole)
                .orElseGet(() -> {

                    if (projectPermissionService
                            .isWorkspaceAdminOrOwner(
                                    project,
                                    user
                            )) {

                        return ProjectRole.PROJECT_ADMIN;
                    }

                    return ProjectRole.VIEWER;
                });
    }

//    private ProjectRole resolveCurrentUserRole(
//            Project project,
//            User user
//    ) {
//
//        return projectMemberRepository
//                .findByProjectAndUser(
//                        project,
//                        user
//                )
//                .map(ProjectMember::getRole)
//                .orElseGet(() -> {
//
//                    boolean workspaceAdmin =
//                            projectPermissionService
//                                    .isWorkspaceAdminOrOwner(
//                                            project,
//                                            user
//                                    );
//
//                    if (workspaceAdmin) {
//
//                        return ProjectRole.PROJECT_ADMIN;
//                    }
//
//                    throw new WorkspaceAccessDeniedException(
//                            "You do not have access to this project"
//                    );
//                });
//    }

    private PagedResponse<ProjectResponse>
    toPagedResponse(
            Page<Project> page,
            List<ProjectResponse> content
    ) {

        return PagedResponse
                .<ProjectResponse>builder()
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

    public void validateProjectAccess(
            Long projectId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Project project =
                getActiveProject(projectId);

        projectPermissionService
                .requireProjectAccess(
                        project,
                        currentUser
                );
    }

    public ProjectStatisticsResponse getProjectStatistics(
            Long projectId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Project project =
                getActiveProject(projectId);

        projectPermissionService
                .requireProjectAccess(
                        project,
                        currentUser
                );

        long memberCount =
                projectMemberRepository.countByProject(
                        project
                );

        return ProjectStatisticsResponse
                .builder()
                .members(memberCount)
                .issues(0)
                .boards(0)
                .sprints(0)
                .build();
    }

    public PagedResponse<ProjectResponse> searchProjects(
            ProjectSearchRequest request,
            Pageable pageable
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Workspace workspace = null;

        if (request.getWorkspaceId() != null) {

            workspace =
                    getActiveWorkspace(
                            request.getWorkspaceId()
                    );

            workspacePermissionService.getMembership(
                    workspace,
                    currentUser
            );
        }

        Specification<Project> specification =

                ProjectSpecification
                        .hasWorkspace(workspace)

                        .and(
                                ProjectSpecification
                                        .hasVisibility(
                                                request.getVisibility()
                                        )
                        )

                        .and(
                                ProjectSpecification
                                        .hasStatus(
                                                request.getStatus()
                                        )
                        )

                        .and(
                                ProjectSpecification
                                        .hasKeyword(
                                                request.getKeyword()
                                        )
                        );

        Page<Project> page =
                projectRepository.findAll(
                        specification,
                        pageable
                );

        List<ProjectResponse> content =
                page.getContent()
                        .stream()
                        .filter(project ->
                                projectPermissionService
                                        .hasProjectAccess(
                                                project,
                                                currentUser
                                        )
                        )
                        .map(project ->
                                projectMapper.toResponse(
                                        project,
                                        getEffectiveProjectRole(
                                                project,
                                                currentUser
                                        )
                                )
                        )
                        .toList();

        return toPagedResponse(
                page,
                content
        );
    }
}
