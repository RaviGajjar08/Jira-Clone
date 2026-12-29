package com.jira.jiraclone.repository;

import com.jira.jiraclone.entity.Issue;
import com.jira.jiraclone.entity.IssueType;
import com.jira.jiraclone.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface IssueRepository
        extends JpaRepository<Issue, Long>,
        JpaSpecificationExecutor<Issue> {

    Optional<Issue> findByIdAndDeletedFalse(
            Long id
    );

    Optional<Issue> findByIssueKeyIgnoreCaseAndDeletedFalse(
            String issueKey
    );

    Page<Issue> findByProjectAndDeletedFalse(
            Project project,
            Pageable pageable
    );

    boolean existsByIssueKeyIgnoreCase(
            String issueKey
    );

    List<Issue> findByParentIssueAndDeletedFalse(
            Issue parentIssue
    );

    List<Issue> findByProjectAndTypeAndDeletedFalse(
            Project project,
            IssueType type
    );

    long countByParentIssueAndDeletedFalse(
            Issue parentIssue
    );

    long countByParentIssueAndTypeAndDeletedFalse(
            Issue parentIssue,
            IssueType type
    );

    List<Issue> findByParentIssueAndTypeAndDeletedFalse(
            Issue parentIssue,
            IssueType type
    );
}