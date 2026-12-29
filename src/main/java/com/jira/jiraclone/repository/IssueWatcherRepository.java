package com.jira.jiraclone.repository;


import com.jira.jiraclone.entity.Issue;
import com.jira.jiraclone.entity.IssueWatcher;
import com.jira.jiraclone.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IssueWatcherRepository
        extends JpaRepository<IssueWatcher, Long> {

    Optional<IssueWatcher>
    findByIssueAndUser(
            Issue issue,
            User user
    );

    List<IssueWatcher>
    findByIssue(
            Issue issue
    );

    boolean existsByIssueAndUser(
            Issue issue,
            User user
    );
}