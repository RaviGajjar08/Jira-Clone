package com.jira.jiraclone.mapper;


import com.jira.jiraclone.dto.ProjectMemberResponse;
import com.jira.jiraclone.entity.ProjectMember;
import com.jira.jiraclone.entity.User;
import org.springframework.stereotype.Component;

@Component
public class ProjectMemberMapper {

    public ProjectMemberResponse toResponse(
            ProjectMember member
    ) {

        User user = member.getUser();

        return ProjectMemberResponse.builder()
                .membershipId(
                        member.getId()
                )
                .userId(
                        user.getId()
                )
                .name(
                        user.getName()
                )
                .email(
                        user.getEmail()
                )
                .avatarUrl(
                        user.getAvatarUrl()
                )
                .status(
                        user.getStatus()
                )
                .role(
                        member.getRole()
                )
                .joinedAt(
                        member.getCreatedAt()
                )
                .build();
    }
}
