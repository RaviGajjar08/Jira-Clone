package com.jira.jiraclone.repository;



//import com.jira.jiraclone.entity.*;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.List;
//import java.util.Optional;
//
//public interface WorkspaceMemberRepository
//        extends JpaRepository<
//        WorkspaceMember,
//        Long
//        > {
//
//    List<WorkspaceMember>
//    findByUser(User user);
//
//    List<WorkspaceMember>
//    findByWorkspace(Workspace workspace);
//
//    Optional<WorkspaceMember>
//    findByWorkspaceAndUser(
//            Workspace workspace,
//            User user
//    );
//}

import com.jira.jiraclone.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkspaceMemberRepository
        extends JpaRepository<WorkspaceMember, Long> {

    List<WorkspaceMember> findByUser(
            User user
    );

    List<WorkspaceMember> findByWorkspace(
            Workspace workspace
    );

    Optional<WorkspaceMember>
    findByWorkspaceAndUser(
            Workspace workspace,
            User user
    );

    boolean existsByWorkspaceAndUser(
            Workspace workspace,
            User user
    );
}