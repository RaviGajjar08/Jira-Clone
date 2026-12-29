package com.jira.jiraclone.mapper;



import com.jira.jiraclone.dto.IssueCommentResponse;
import com.jira.jiraclone.entity.IssueComment;
import org.springframework.stereotype.Component;

@Component
public class IssueCommentMapper {

    public IssueCommentResponse toResponse(
            IssueComment comment
    ) {

        return IssueCommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .authorId(
                        comment.getAuthor().getId()
                )
                .authorName(
                        comment.getAuthor().getName()
                )
                .authorAvatarUrl(
                        comment.getAuthor().getAvatarUrl()
                )
                .createdAt(
                        comment.getCreatedAt()
                )
                .updatedAt(
                        comment.getUpdatedAt()
                )
                .build();
    }
}