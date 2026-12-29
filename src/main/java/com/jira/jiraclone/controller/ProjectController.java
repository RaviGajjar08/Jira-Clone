package com.jira.jiraclone.controller;



import com.jira.jiraclone.dto.*;
import com.jira.jiraclone.entity.ProjectStatus;
import com.jira.jiraclone.entity.ProjectVisibility;
import com.jira.jiraclone.response.ApiResponse;
import com.jira.jiraclone.response.PagedResponse;
import com.jira.jiraclone.service.ActivityLogService;
import com.jira.jiraclone.service.ProjectMemberService;
import com.jira.jiraclone.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService
            projectService;

    private final ProjectMemberService
            projectMemberService;

    private final ActivityLogService
            activityLogService;

    @PostMapping(
            "/workspaces/{workspaceId}/projects"
    )
    public ApiResponse<ProjectResponse>
    createProject(
            @PathVariable Long workspaceId,
            @Valid
            @RequestBody
            CreateProjectRequest request
    ) {

        return ApiResponse
                .<ProjectResponse>builder()
                .success(true)
                .message(
                        "Project created successfully"
                )
                .data(
                        projectService.createProject(
                                workspaceId,
                                request
                        )
                )
                .build();
    }

    @GetMapping("/projects/{projectId}")
    public ApiResponse<ProjectResponse>
    getProject(
            @PathVariable Long projectId
    ) {

        return ApiResponse
                .<ProjectResponse>builder()
                .success(true)
                .message(
                        "Project fetched successfully"
                )
                .data(
                        projectService.getProject(
                                projectId
                        )
                )
                .build();
    }

    @PutMapping("/projects/{projectId}")
    public ApiResponse<ProjectResponse>
    updateProject(
            @PathVariable Long projectId,
            @Valid
            @RequestBody
            UpdateProjectRequest request
    ) {

        return ApiResponse
                .<ProjectResponse>builder()
                .success(true)
                .message(
                        "Project updated successfully"
                )
                .data(
                        projectService.updateProject(
                                projectId,
                                request
                        )
                )
                .build();
    }

    @DeleteMapping("/projects/{projectId}")
    public ApiResponse<Void>
    deleteProject(
            @PathVariable Long projectId
    ) {

        projectService.deleteProject(
                projectId
        );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "Project deleted successfully"
                )
                .data(null)
                .build();
    }

    @GetMapping(
            "/workspaces/{workspaceId}/projects"
    )
    public ApiResponse<
            PagedResponse<ProjectResponse>
            >
    getWorkspaceProjects(
            @PathVariable Long workspaceId,

            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction =
                            Sort.Direction.DESC
            )
            Pageable pageable
    ) {

        return ApiResponse
                .<PagedResponse<ProjectResponse>>
                        builder()
                .success(true)
                .message(
                        "Projects fetched successfully"
                )
                .data(
                        projectService
                                .getWorkspaceProjects(
                                        workspaceId,
                                        pageable
                                )
                )
                .build();
    }

    @GetMapping("/projects/my")
    public ApiResponse<
            PagedResponse<ProjectResponse>
            >
    getMyProjects(

            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction =
                            Sort.Direction.DESC
            )
            Pageable pageable
    ) {

        return ApiResponse
                .<PagedResponse<ProjectResponse>>
                        builder()
                .success(true)
                .message(
                        "Projects fetched successfully"
                )
                .data(
                        projectService
                                .getMyProjects(
                                        pageable
                                )
                )
                .build();
    }

    @PostMapping("/projects/{projectId}/members")
    public ApiResponse<ProjectMemberResponse>
    addProjectMember(
            @PathVariable Long projectId,
            @Valid
            @RequestBody
            AddProjectMemberRequest request
    ) {

        return ApiResponse
                .<ProjectMemberResponse>builder()
                .success(true)
                .message(
                        "Project member added successfully"
                )
                .data(
                        projectMemberService.addMember(
                                projectId,
                                request
                        )
                )
                .build();
    }


    @GetMapping("/projects/{projectId}/members")
    public ApiResponse<List<ProjectMemberResponse>>
    getProjectMembers(
            @PathVariable Long projectId
    ) {

        return ApiResponse
                .<List<ProjectMemberResponse>>builder()
                .success(true)
                .message(
                        "Project members fetched successfully"
                )
                .data(
                        projectMemberService.getMembers(
                                projectId
                        )
                )
                .build();
    }

    @PutMapping(
            "/projects/{projectId}/members/{userId}/role"
    )
    public ApiResponse<ProjectMemberResponse>
    updateProjectMemberRole(
            @PathVariable Long projectId,
            @PathVariable Long userId,
            @Valid
            @RequestBody
            UpdateProjectMemberRoleRequest request
    ) {

        return ApiResponse
                .<ProjectMemberResponse>builder()
                .success(true)
                .message(
                        "Project member role updated successfully"
                )
                .data(
                        projectMemberService
                                .updateMemberRole(
                                        projectId,
                                        userId,
                                        request
                                )
                )
                .build();
    }

    @DeleteMapping(
            "/projects/{projectId}/members/{userId}"
    )
    public ApiResponse<Void>
    removeProjectMember(
            @PathVariable Long projectId,
            @PathVariable Long userId
    ) {

        projectMemberService.removeMember(
                projectId,
                userId
        );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "Project member removed successfully"
                )
                .data(null)
                .build();
    }

    @DeleteMapping(
            "/projects/{projectId}/leave"
    )
    public ApiResponse<Void>
    leaveProject(
            @PathVariable Long projectId
    ) {

        projectMemberService.leaveProject(
                projectId
        );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "You left the project successfully"
                )
                .data(null)
                .build();
    }

    @GetMapping(
            "/projects/{projectId}/available-members"
    )
    public ApiResponse<
            PagedResponse<WorkspaceMemberResponse>
            >
    searchAvailableMembers(
            @PathVariable Long projectId,
            @RequestParam(defaultValue = "")
            String keyword,
            @PageableDefault(size = 20)
            Pageable pageable
    ) {

        return ApiResponse
                .<PagedResponse<WorkspaceMemberResponse>>
                        builder()
                .success(true)
                .message(
                        "Available members fetched successfully"
                )
                .data(
                        projectMemberService
                                .searchAvailableMembers(
                                        projectId,
                                        keyword,
                                        pageable
                                )
                )
                .build();
    }

    @GetMapping("/projects/{projectId}/activities")
    public ApiResponse<
            PagedResponse<ActivityLogResponse>
            >
    getProjectActivities(
            @PathVariable Long projectId,
            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {

        projectService.validateProjectAccess(
                projectId
        );

        return ApiResponse
                .<PagedResponse<ActivityLogResponse>>
                        builder()
                .success(true)
                .message(
                        "Project activities fetched successfully"
                )
                .data(
                        activityLogService
                                .getEntityHistory(
                                        "PROJECT",
                                        projectId,
                                        pageable
                                )
                )
                .build();
    }

    @PutMapping("/projects/{projectId}/archive")
    public ApiResponse<Void> archiveProject(
            @PathVariable Long projectId
    ) {

        projectService.archiveProject(
                projectId
        );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "Project archived successfully"
                )
                .data(null)
                .build();
    }

    @PutMapping("/projects/{projectId}/restore")
    public ApiResponse<Void> restoreProject(
            @PathVariable Long projectId
    ) {

        projectService.restoreProject(
                projectId
        );

        return ApiResponse
                .<Void>builder()
                .success(true)
                .message(
                        "Project restored successfully"
                )
                .data(null)
                .build();
    }

    @GetMapping("/projects/{projectId}/stats")
    public ApiResponse<ProjectStatisticsResponse>
    getProjectStatistics(
            @PathVariable Long projectId
    ) {

        return ApiResponse
                .<ProjectStatisticsResponse>builder()
                .success(true)
                .message("Project statistics fetched successfully")
                .data(
                        projectService.getProjectStatistics(
                                projectId
                        )
                )
                .build();
    }

    @GetMapping("/projects/search")
    public ApiResponse<PagedResponse<ProjectResponse>>
    searchProjects(

            @RequestParam(required = false)
            String keyword,

            @RequestParam(required = false)
            Long workspaceId,

            @RequestParam(required = false)
            ProjectVisibility visibility,

            @RequestParam(required = false)
            ProjectStatus status,

            Pageable pageable
    ) {

        ProjectSearchRequest request =
                new ProjectSearchRequest();

        request.setKeyword(keyword);
        request.setWorkspaceId(workspaceId);
        request.setVisibility(visibility);
        request.setStatus(status);

        return ApiResponse
                .<PagedResponse<ProjectResponse>>builder()
                .success(true)
                .message("Projects fetched successfully")
                .data(
                        projectService.searchProjects(
                                request,
                                pageable
                        )
                )
                .build();
    }


}
