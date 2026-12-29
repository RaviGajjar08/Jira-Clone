//package com.jira.jiraclone.entity;
//
//
//
//import jakarta.persistence.*;
//import lombok.*;
//
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "workspace_invitations")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class WorkspaceInvitation
//        extends AuditableEntity {
//
//    private String email;
//
//    private String token;
//
//    private boolean accepted;
//
//    private LocalDateTime expiryDate;
//
//    @ManyToOne
//    private Workspace workspace;
//
//    @Enumerated(EnumType.STRING)
//    private WorkspaceRole role;
//}


package com.jira.jiraclone.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "workspace_invitations",
        indexes = {
                @Index(
                        name = "idx_workspace_invitation_token",
                        columnList = "token"
                ),
                @Index(
                        name = "idx_workspace_invitation_email",
                        columnList = "email"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkspaceInvitation extends AuditableEntity {

    @Column(nullable = false)
    private String email;

    @Column(
            nullable = false,
            unique = true
    )
    private String token;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvitationStatus status;

    @Column(nullable = false)
    private LocalDateTime expiryDate;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "workspace_id",
            nullable = false
    )
    private Workspace workspace;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkspaceRole role;
}