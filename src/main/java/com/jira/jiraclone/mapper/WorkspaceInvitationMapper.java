package com.jira.jiraclone.mapper;


import com.jira.jiraclone.dto.WorkspaceInvitationResponse;
import com.jira.jiraclone.entity.WorkspaceInvitation;
import org.springframework.stereotype.Component;

@Component
public class WorkspaceInvitationMapper {

    public WorkspaceInvitationResponse toResponse(
            WorkspaceInvitation invitation
    ) {

        return WorkspaceInvitationResponse.builder()
                .id(invitation.getId())
                .email(invitation.getEmail())
                .workspaceId(
                        invitation.getWorkspace().getId()
                )
                .workspaceName(
                        invitation.getWorkspace().getName()
                )
                .role(invitation.getRole())
                .status(invitation.getStatus())
                .expiryDate(invitation.getExpiryDate())
                .createdAt(invitation.getCreatedAt())
                .build();
    }
}
