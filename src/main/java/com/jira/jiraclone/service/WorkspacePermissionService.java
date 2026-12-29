package com.jira.jiraclone.service;


import com.jira.jiraclone.entity.*;
import com.jira.jiraclone.exception.ResourceNotFoundException;
import com.jira.jiraclone.repository.WorkspaceMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WorkspacePermissionService {

    private final WorkspaceMemberRepository memberRepository;

    public WorkspaceMember getMembership(
            Workspace workspace,
            User user
    ) {

        return memberRepository
                .findByWorkspaceAndUser(workspace, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "You are not a workspace member."
                        ));
    }

    public void requireAdminOrOwner(
            Workspace workspace,
            User user
    ) {

        WorkspaceMember member =
                getMembership(workspace, user);

        if (member.getRole() != WorkspaceRole.ADMIN &&
                member.getRole() != WorkspaceRole.OWNER) {

            throw new RuntimeException(
                    "Access denied."
            );
        }
    }

    public void requireOwner(
            Workspace workspace,
            User user
    ) {

        WorkspaceMember member =
                getMembership(workspace, user);

        if (member.getRole() != WorkspaceRole.OWNER) {

            throw new RuntimeException(
                    "Only workspace owner can perform this action."
            );
        }
    }

}
