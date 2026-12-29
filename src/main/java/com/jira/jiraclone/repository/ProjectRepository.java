package com.jira.jiraclone.repository;

import com.jira.jiraclone.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProjectRepository
        extends JpaRepository<Project, Long>,
        JpaSpecificationExecutor<Project> {

    boolean existsByWorkspaceAndKeyIgnoreCaseAndStatusNot(
            Workspace workspace,
            String key,
            ProjectStatus status
    );

    Optional<Project> findByIdAndStatusNot(
            Long id,
            ProjectStatus status
    );

    Page<Project> findByWorkspaceAndStatusNot(
            Workspace workspace,
            ProjectStatus status,
            Pageable pageable
    );

    @Query("""
SELECT DISTINCT p
FROM Project p
WHERE p.workspace = :workspace
  AND p.status <> com.jira.jiraclone.entity.ProjectStatus.DELETED
  AND (
      p.visibility = com.jira.jiraclone.entity.ProjectVisibility.WORKSPACE
      OR EXISTS (
          SELECT pm.id
          FROM ProjectMember pm
          WHERE pm.project = p
            AND pm.user = :user
      )
)
""")

    Page<Project> findAccessibleProjects(
            @Param("workspace") Workspace workspace,
            @Param("user") User user,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT p
        FROM Project p
        WHERE p.id = :projectId
""")
    Optional<Project> findByIdForUpdate(
            @Param("projectId") Long projectId
    );


}
