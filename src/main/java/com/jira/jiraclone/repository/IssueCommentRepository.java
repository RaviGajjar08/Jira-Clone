package com.jira.jiraclone.repository;



import com.jira.jiraclone.entity.Issue;
import com.jira.jiraclone.entity.IssueComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IssueCommentRepository
        extends JpaRepository<IssueComment, Long> {

    Page<IssueComment>
    findByIssueAndDeletedFalse(
            Issue issue,
            Pageable pageable
    );
}