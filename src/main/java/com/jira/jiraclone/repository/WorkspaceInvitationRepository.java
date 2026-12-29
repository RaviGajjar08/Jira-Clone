package com.jira.jiraclone.repository;

import com.jira.jiraclone.entity.InvitationStatus;
import com.jira.jiraclone.entity.Workspace;
import com.jira.jiraclone.entity.WorkspaceInvitation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface WorkspaceInvitationRepository
        extends JpaRepository<
        WorkspaceInvitation,
        Long
        > {


    /*
     * =========================================================
     * FIND BY TOKEN
     * =========================================================
     */

    Optional<WorkspaceInvitation>
    findByToken(
            String token
    );


    /*
     * =========================================================
     * FIND PENDING INVITATION FOR WORKSPACE + EMAIL
     * =========================================================
     */

    Optional<WorkspaceInvitation>
    findByWorkspaceAndEmailAndStatus(
            Workspace workspace,
            String email,
            InvitationStatus status
    );


    /*
     * =========================================================
     * FIND WORKSPACE INVITATIONS BY STATUS
     * =========================================================
     */

    List<WorkspaceInvitation>
    findByWorkspaceAndStatus(
            Workspace workspace,
            InvitationStatus status
    );


    /*
     * =========================================================
     * FIND USER INVITATIONS
     * =========================================================
     *
     * Used for the logged-in user's dashboard.
     *
     * EmailIgnoreCase makes the query safe if an older
     * invitation contains different email casing.
     */

    List<WorkspaceInvitation>
    findByEmailIgnoreCaseAndStatusOrderByCreatedAtDesc(
            String email,
            InvitationStatus status
    );

}