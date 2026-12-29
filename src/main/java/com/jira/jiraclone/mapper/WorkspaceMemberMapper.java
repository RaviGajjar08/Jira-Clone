package com.jira.jiraclone.mapper;



import com.jira.jiraclone.dto.WorkspaceMemberResponse;
import com.jira.jiraclone.entity.User;
import com.jira.jiraclone.entity.WorkspaceMember;
import org.springframework.stereotype.Component;

@Component
public class WorkspaceMemberMapper {

    public WorkspaceMemberResponse toResponse(
            WorkspaceMember member
    ) {

        User user = member.getUser();

        return WorkspaceMemberResponse.builder()
                .membershipId(member.getId())
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .avatarUrl(user.getAvatarUrl())
                .status(user.getStatus())
                .role(member.getRole())
                .joinedAt(member.getCreatedAt())
                .build();
    }
}