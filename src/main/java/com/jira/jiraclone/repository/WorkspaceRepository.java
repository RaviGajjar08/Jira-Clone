package com.jira.jiraclone.repository;



import com.jira.jiraclone.entity.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkspaceRepository
        extends JpaRepository<
        Workspace,
        Long
        > {
}