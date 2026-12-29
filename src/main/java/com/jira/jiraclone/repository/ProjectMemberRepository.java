package com.jira.jiraclone.repository;



import com.jira.jiraclone.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectMemberRepository
        extends JpaRepository<ProjectMember, Long> {

    List<ProjectMember> findByProject(
            Project project
    );

    long countByProjectAndRole(
            Project project,
            ProjectRole role
    );

    Optional<ProjectMember>
    findByProjectAndUser(
            Project project,
            User user
    );

    boolean existsByProjectAndUser(
            Project project,
            User user
    );

    Page<ProjectMember> findByUserAndProjectStatusNot(
            User user,
            ProjectStatus status,
            Pageable pageable
    );

    Page<ProjectMember>
    findByProject(
            Project project,
            Pageable pageable
    );

    long countByProject(Project project);

    @Query("""
    SELECT wm
    FROM WorkspaceMember wm
    JOIN wm.user u
    WHERE wm.workspace = :workspace
      AND NOT EXISTS (
          SELECT pm.id
          FROM ProjectMember pm
          WHERE pm.project = :project
            AND pm.user = u
      )
      AND (
          LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
          OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
      )
""")
    Page<WorkspaceMember> searchAvailableMembers(
            @Param("workspace") Workspace workspace,
            @Param("project") Project project,
            @Param("keyword") String keyword,
            Pageable pageable
    );


}
