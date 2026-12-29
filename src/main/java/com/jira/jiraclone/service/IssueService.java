package com.jira.jiraclone.service;


import com.jira.jiraclone.dto.*;
import com.jira.jiraclone.dto.issue.*;
import com.jira.jiraclone.entity.*;
import com.jira.jiraclone.exception.ResourceNotFoundException;
import com.jira.jiraclone.exception.WorkspaceOperationException;
import com.jira.jiraclone.mapper.IssueMapper;
import com.jira.jiraclone.repository.IssueRepository;
import com.jira.jiraclone.repository.ProjectRepository;
import com.jira.jiraclone.repository.UserRepository;
import com.jira.jiraclone.response.PagedResponse;
import com.jira.jiraclone.util.ActivityActions;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.jira.jiraclone.specification.IssueSpecification;
import org.springframework.data.jpa.domain.Specification;


import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class IssueService {

    private final IssueRepository issueRepository;

    private final ProjectRepository projectRepository;

    private final UserRepository userRepository;

    private final CurrentUserService currentUserService;

    private final ProjectPermissionService
            projectPermissionService;

    private final IssueMapper issueMapper;

    private final ActivityLogService activityLogService;

    private final IssueWorkflowService
            issueWorkflowService;

    private final IssueHierarchyService
            issueHierarchyService;



    @Transactional
    public IssueResponse createIssue(
            Long projectId,
            CreateIssueRequest request
    ) {



        User reporter =
                currentUserService.getCurrentUser();

        /*
         * Lock project row while allocating
         * the next issue number.
         */
        Project project =
                projectRepository
                        .findByIdForUpdate(projectId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project not found"
                                )
                        );

        validateProjectExists(project);

        projectPermissionService
                .requireIssueCreatePermission(
                        project,
                        reporter
                );

        User assignee = null;

        if (request.getAssigneeId() != null) {

            assignee =
                    getValidAssignee(
                            project,
                            request.getAssigneeId()
                    );
        }

        Issue parentIssue = null;

        if (request.getParentIssueId() != null) {

            parentIssue =
                    getActiveIssue(
                            request.getParentIssueId()
                    );

            if (!parentIssue.getProject()
                    .getId()
                    .equals(project.getId())) {

                throw new WorkspaceOperationException(
                        "Parent issue must belong to the same project"
                );
            }
        }

        Issue hierarchyValidationIssue =
                Issue.builder()
                        .type(request.getType())
                        .project(project)
                        .build();

        issueHierarchyService.validateParent(
                hierarchyValidationIssue,
                parentIssue
        );

        Long issueNumber =
                project.getNextIssueNumber();

        String issueKey =
                project.getKey()
                        .toUpperCase(Locale.ROOT)
                        + "-"
                        + issueNumber;

        /*
         * Defensive check.
         *
         * Normally impossible because the project
         * row is locked and issue_key is unique.
         */
        if (issueRepository
                .existsByIssueKeyIgnoreCase(
                        issueKey
                )) {

            throw new WorkspaceOperationException(
                    "Issue key already exists"
            );
        }

        Issue issue =
                Issue.builder()
                        .issueKey(issueKey)
                        .title(
                                request.getTitle()
                                        .trim()
                        )
                        .description(
                                request.getDescription()
                        )
                        .type(
                                request.getType()
                        )
                        .priority(
                                request.getPriority()
                        )
                        .status(
                                IssueStatus.TODO
                        )
                        .dueDate(
                                request.getDueDate()
                        )
                        .assignee(assignee)
                        .reporter(reporter)
                        .project(project)
                        .parentIssue(parentIssue)
                        .deleted(false)
                        .build();

        issueRepository.save(issue);

        /*
         * Allocate the next number.
         */
        project.setNextIssueNumber(
                issueNumber + 1
        );

        projectRepository.save(project);

        activityLogService.logActivity(
                ActivityActions.ISSUE_CREATED,
                "ISSUE",
                issue.getId(),
                reporter.getEmail(),
                "Created issue "
                        + issue.getIssueKey()
        );

        return issueMapper.toResponse(issue);
    }

    @Transactional(readOnly = true)
    public IssueResponse getIssue(
            Long issueId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                getActiveIssue(issueId);

        projectPermissionService
                .requireProjectAccess(
                        issue.getProject(),
                        currentUser
                );

        return issueMapper.toResponse(issue);
    }

    @Transactional(readOnly = true)
    public IssueResponse getIssueByKey(
            String issueKey
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                issueRepository
                        .findByIssueKeyIgnoreCaseAndDeletedFalse(
                                issueKey.trim()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Issue not found"
                                )
                        );

        validateProjectExists(
                issue.getProject()
        );

        projectPermissionService
                .requireProjectAccess(
                        issue.getProject(),
                        currentUser
                );

        return issueMapper.toResponse(issue);
    }

    @Transactional(readOnly = true)
    public PagedResponse<IssueResponse>
    getProjectIssues(
            Long projectId,
            Pageable pageable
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

        validateProjectExists(project);

        projectPermissionService
                .requireProjectAccess(
                        project,
                        currentUser
                );

        Page<Issue> page =
                issueRepository
                        .findByProjectAndDeletedFalse(
                                project,
                                pageable
                        );

        List<IssueResponse> content =
                page.getContent()
                        .stream()
                        .map(issueMapper::toResponse)
                        .toList();

        return PagedResponse
                .<IssueResponse>builder()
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

    public Issue getActiveIssue(
            Long issueId
    ) {

        Issue issue =
                issueRepository
                        .findByIdAndDeletedFalse(
                                issueId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Issue not found"
                                )
                        );

        validateProjectExists(
                issue.getProject()
        );

        return issue;
    }

    private User getValidAssignee(
            Project project,
            Long userId
    ) {

        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Assignee not found"
                                )
                        );

        ProjectRole role;

        try {

            role =
                    projectPermissionService
                            .getEffectiveRole(
                                    project,
                                    user
                            );

        } catch (RuntimeException ex) {

            throw new WorkspaceOperationException(
                    "Assignee does not have access to this project"
            );
        }

        if (role == ProjectRole.VIEWER) {

            throw new WorkspaceOperationException(
                    "Viewer cannot be assigned to an issue"
            );
        }

        return user;
    }


    private void validateProjectExists(
            Project project
    ) {

        if (project.getStatus()
                == ProjectStatus.DELETED) {

            throw new ResourceNotFoundException(
                    "Project not found"
            );
        }
    }

    private void validateProjectWritable(
            Project project
    ) {

        validateProjectExists(project);

        if (project.getStatus()
                == ProjectStatus.ARCHIVED) {

            throw new WorkspaceOperationException(
                    "Archived project cannot be modified"
            );
        }
    }

    public IssueResponse updateIssue(
            Long issueId,
            UpdateIssueRequest request
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                getActiveIssue(issueId);

        Project project =
                issue.getProject();

        validateProjectWritable(project);

        projectPermissionService
                .requireIssueEditPermission(
                        project,
                        currentUser
                );


        issue.setTitle(
                request.getTitle()
                        .trim()
        );

        issue.setDescription(
                request.getDescription()
        );

        if(request.getType() != null) {
            issue.setType(
                    request.getType()
            );
        }

        if(request.getPriority() != null) {
            issue.setPriority(
                    request.getPriority()
            );
        }

        if(request.getDueDate() != null) {
            issue.setDueDate(
                    request.getDueDate()
            );
        }



        issueRepository.save(issue);

        activityLogService.logActivity(
                ActivityActions.ISSUE_UPDATED,
                "ISSUE",
                issue.getId(),
                currentUser.getEmail(),
                "Updated issue "
                        + issue.getIssueKey()
        );

        return issueMapper.toResponse(issue);
    }

    @Transactional
    public IssueResponse assignIssue(
            Long issueId,
            AssignIssueRequest request
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                getActiveIssue(issueId);

        Project project =
                issue.getProject();

        projectPermissionService
                .requireIssueAssignPermission(
                        project,
                        currentUser
                );

        User assignee =
                getValidAssignee(
                        project,
                        request.getUserId()
                );

        issue.setAssignee(assignee);

        issueRepository.save(issue);

        activityLogService.logActivity(
                ActivityActions.ISSUE_ASSIGNED,
                "ISSUE",
                issue.getId(),
                currentUser.getEmail(),
                "Assigned "
                        + issue.getIssueKey()
                        + " to "
                        + assignee.getEmail()
        );

        return issueMapper.toResponse(issue);
    }


    @Transactional
    public IssueResponse unassignIssue(
            Long issueId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                getActiveIssue(issueId);

        projectPermissionService
                .requireIssueAssignPermission(
                        issue.getProject(),
                        currentUser
                );

        issue.setAssignee(null);

        issueRepository.save(issue);

        activityLogService.logActivity(
                ActivityActions.ISSUE_ASSIGNED,
                "ISSUE",
                issue.getId(),
                currentUser.getEmail(),
                "Unassigned "
                        + issue.getIssueKey()
        );

        return issueMapper.toResponse(issue);
    }

    @Transactional
    public IssueResponse changeStatus(
            Long issueId,
            ChangeIssueStatusRequest request
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                getActiveIssue(issueId);

        projectPermissionService
                .requireIssueTransitionPermission(
                        issue.getProject(),
                        currentUser
                );

        IssueStatus oldStatus =
                issue.getStatus();

        IssueStatus newStatus =
                request.getStatus();

        issueWorkflowService
                .validateTransition(
                        oldStatus,
                        newStatus
                );

        issue.setStatus(newStatus);

        issueRepository.save(issue);

        activityLogService.logActivity(
                ActivityActions.ISSUE_STATUS_CHANGED,
                "ISSUE",
                issue.getId(),
                currentUser.getEmail(),
                "Changed "
                        + issue.getIssueKey()
                        + " from "
                        + oldStatus
                        + " to "
                        + newStatus
        );

        return issueMapper.toResponse(issue);
    }

    @Transactional
    public void deleteIssue(
            Long issueId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                getActiveIssue(issueId);

        projectPermissionService
                .requireIssueDeletePermission(
                        issue.getProject(),
                        currentUser
                );

        issue.setDeleted(true);

        issueRepository.save(issue);

        activityLogService.logActivity(
                ActivityActions.ISSUE_DELETED,
                "ISSUE",
                issue.getId(),
                currentUser.getEmail(),
                "Deleted issue "
                        + issue.getIssueKey()
        );
    }

    @Transactional(readOnly = true)
    public PagedResponse<IssueResponse>
    searchIssues(
            Long projectId,
            String keyword,
            IssueStatus status,
            IssuePriority priority,
            IssueType type,
            Long assigneeId,
            Pageable pageable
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

        validateProjectExists(project);

        projectPermissionService
                .requireProjectAccess(
                        project,
                        currentUser
                );

        Specification<Issue> specification =
                Specification
                        .where(
                                IssueSpecification
                                        .belongsToProject(
                                                projectId
                                        )
                        )
                        .and(
                                IssueSpecification
                                        .notDeleted()
                        )
                        .and(
                                IssueSpecification
                                        .keyword(keyword)
                        )
                        .and(
                                IssueSpecification
                                        .hasStatus(status)
                        )
                        .and(
                                IssueSpecification
                                        .hasPriority(priority)
                        )
                        .and(
                                IssueSpecification
                                        .hasType(type)
                        )
                        .and(
                                IssueSpecification
                                        .assignedTo(
                                                assigneeId
                                        )
                        );

        Page<Issue> page =
                issueRepository.findAll(
                        specification,
                        pageable
                );

        List<IssueResponse> content =
                page.getContent()
                        .stream()
                        .map(issueMapper::toResponse)
                        .toList();

        return PagedResponse
                .<IssueResponse>builder()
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

    public void validateIssueAccess(
            Long issueId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                getActiveIssue(issueId);

        projectPermissionService
                .requireProjectAccess(
                        issue.getProject(),
                        currentUser
                );
    }

    @Transactional(readOnly = true)
    public IssueHierarchyResponse getIssueHierarchy(
            Long issueId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue issue =
                getActiveIssue(issueId);

        projectPermissionService
                .requireProjectAccess(
                        issue.getProject(),
                        currentUser
                );

        List<IssueResponse> children =
                issueRepository
                        .findByParentIssueAndDeletedFalse(
                                issue
                        )
                        .stream()
                        .map(issueMapper::toResponse)
                        .toList();

        return IssueHierarchyResponse
                .builder()
                .issue(
                        issueMapper.toResponse(issue)
                )
                .children(children)
                .build();
    }

    @Transactional(readOnly = true)
    public List<IssueResponse> getEpicIssues(
            Long issueId
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        Issue epic =
                getActiveIssue(issueId);

        projectPermissionService
                .requireProjectAccess(
                        epic.getProject(),
                        currentUser
                );

        if (epic.getType()
                != IssueType.EPIC) {

            throw new WorkspaceOperationException(
                    "Issue is not an Epic"
            );
        }

        return issueRepository
                .findByParentIssueAndDeletedFalse(
                        epic
                )
                .stream()
                .map(issueMapper::toResponse)
                .toList();
    }

    @Transactional
    public IssueResponse changeParent(
            Long issueId,
            ChangeIssueParentRequest request,
            Authentication authentication) {

        User currentUser = currentUserService.getCurrentUser();

        Issue issue = getActiveIssue(issueId);

        projectPermissionService.requireIssueEditPermission(
                issue.getProject(),
                currentUser
        );

        Issue parent = issueRepository
                .findByIdAndDeletedFalse(request.getParentIssueId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Parent issue not found"
                ));

        issueHierarchyService.validateParent(issue, parent);

        Issue oldParent = issue.getParentIssue();

        issue.setParentIssue(parent);

        Issue saved = issueRepository.save(issue);

        activityLogService.logActivity(
                ActivityActions.ISSUE_PARENT_CHANGED,
                "ISSUE",
                saved.getId(),
                currentUser.getEmail(),
                "Parent changed from "
                        + (oldParent != null ? oldParent.getIssueKey() : "none")
                        + " to "
                        + parent.getIssueKey()
        );

        return issueMapper.toResponse(saved);
    }

    @Transactional
    public IssueResponse removeParent(
            Long issueId,
            Authentication authentication) {

        User currentUser = currentUserService.getCurrentUser();

        Issue issue = getActiveIssue(issueId);

        projectPermissionService.requireIssueEditPermission(
                issue.getProject(),
                currentUser
        );

        if (issue.getParentIssue() == null) {
            throw new WorkspaceOperationException(
                    "Issue does not have a parent"
            );
        }

        if (issue.getType() == IssueType.SUBTASK) {
            throw new WorkspaceOperationException(
                    "A subtask cannot exist without a parent"
            );
        }

        String oldParentKey = issue.getParentIssue().getIssueKey();

        issue.setParentIssue(null);

        Issue saved = issueRepository.save(issue);

        activityLogService.logActivity(
                ActivityActions.ISSUE_PARENT_REMOVED,
                "ISSUE",
                saved.getId(),
                currentUser.getEmail(),
                "Parent " + oldParentKey + " removed"
        );

        return issueMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<IssueResponse> getSubtasks(
            Long issueId,
            Authentication authentication) {

        User currentUser = currentUserService.getCurrentUser();

        Issue parent = getActiveIssue(issueId);

        validateIssueAccess(parent.getId());

        List<Issue> subtasks =
                issueRepository.findByParentIssueAndDeletedFalse(parent);

        return subtasks.stream()
                .map(issueMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public IssueSubtaskCountResponse getSubtaskCount(
            Long issueId,
            Authentication authentication) {

        User currentUser = currentUserService.getCurrentUser();

        Issue issue = getActiveIssue(issueId);

        validateIssueAccess(issue.getId());

        long total = issueRepository
                .countByParentIssueAndTypeAndDeletedFalse(
                        issue,
                        IssueType.SUBTASK
                );

        long completed = issueRepository
                .findByParentIssueAndTypeAndDeletedFalse(
                        issue,
                        IssueType.SUBTASK
                )
                .stream()
                .filter(subtask -> subtask.getStatus() == IssueStatus.DONE)
                .count();

        return IssueSubtaskCountResponse.builder()
                .issueId(issue.getId())
                .issueKey(issue.getIssueKey())
                .totalSubtasks(total)
                .completedSubtasks(completed)
                .build();
    }

    @Transactional
    public IssueResponse convertToSubtask(
            Long issueId,
            Long parentIssueId,
            Authentication authentication) {

        User currentUser = currentUserService.getCurrentUser();

        Issue issue = getActiveIssue(issueId);

        projectPermissionService.requireIssueEditPermission(
                issue.getProject(),
                currentUser
        );

        Issue parent = issueRepository
                .findByIdAndDeletedFalse(parentIssueId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Parent issue not found"
                ));

        issueHierarchyService.validateCanConvertToSubtask(
                issue,
                parent
        );

        IssueType oldType = issue.getType();

        issue.setType(IssueType.SUBTASK);
        issue.setParentIssue(parent);

        Issue saved = issueRepository.save(issue);

        activityLogService.logActivity(
                ActivityActions.ISSUE_TYPE_CHANGED,
                "ISSUE",
                saved.getId(),
                currentUser.getEmail(),
                "Issue type changed from "
                        + oldType
                        + " to SUBTASK"
        );

        activityLogService.logActivity(
                ActivityActions.ISSUE_PARENT_CHANGED,
                "ISSUE",
                saved.getId(),
                currentUser.getEmail(),
                "Parent set to "
                        + parent.getIssueKey()
        );

        return issueMapper.toResponse(saved);
    }

    @Transactional
    public IssueResponse convertFromSubtask(
            Long issueId,
            ChangeIssueTypeRequest request,
            Authentication authentication) {

        User currentUser = currentUserService.getCurrentUser();

        Issue issue = getActiveIssue(issueId);

        projectPermissionService.requireIssueEditPermission(
                issue.getProject(),
                currentUser
        );

        issueHierarchyService.validateCanConvertToNormalIssue(issue);

        if (request.getType() == IssueType.SUBTASK) {
            throw new WorkspaceOperationException(
                    "Issue is already a subtask"
            );
        }

        IssueType oldType = issue.getType();

        issue.setType(request.getType());
        issue.setParentIssue(null);

        Issue saved = issueRepository.save(issue);

        activityLogService.logActivity(
                ActivityActions.ISSUE_TYPE_CHANGED,
                "ISSUE",
                saved.getId(),
                currentUser.getEmail(),
                "Issue type changed from "
                        + oldType
                        + " to "
                        + request.getType()
        );

        activityLogService.logActivity(
                ActivityActions.ISSUE_PARENT_REMOVED,
                "ISSUE",
                saved.getId(),
                currentUser.getEmail(),
                "Subtask parent removed during conversion"
        );

        return issueMapper.toResponse(saved);
    }


    @Transactional(readOnly = true)
    public IssueProgressResponse getIssueProgress(
            Long issueId,
            Authentication authentication) {

        User currentUser = currentUserService.getCurrentUser();

        Issue issue = getActiveIssue(issueId);

        validateIssueAccess(issue.getId());

        if (issue.getType() != IssueType.EPIC) {
            throw new WorkspaceOperationException(
                    "Progress is available only for Epics"
            );
        }

        List<Issue> children =
                issueRepository.findByParentIssueAndDeletedFalse(issue);

        long total = children.size();

        long completed = children.stream()
                .filter(child -> child.getStatus() == IssueStatus.DONE)
                .count();

        double percentage = total == 0
                ? 0.0
                : ((double) completed / total) * 100.0;

        return IssueProgressResponse.builder()
                .issueId(issue.getId())
                .issueKey(issue.getIssueKey())
                .issueType(issue.getType().name())
                .totalChildren(total)
                .completedChildren(completed)
                .progressPercentage(
                        Math.round(percentage * 100.0) / 100.0
                )
                .build();
    }


}
