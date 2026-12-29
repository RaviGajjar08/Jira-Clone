package com.jira.jiraclone.service;

import com.jira.jiraclone.dto.UpdateProfileRequest;
import com.jira.jiraclone.dto.UpdateStatusRequest;
import com.jira.jiraclone.dto.UpdateUserRoleRequest;
import com.jira.jiraclone.dto.UserResponse;
import com.jira.jiraclone.entity.User;
import com.jira.jiraclone.exception.ResourceNotFoundException;
import com.jira.jiraclone.mapper.UserMapper;
import com.jira.jiraclone.repository.UserRepository;
import com.jira.jiraclone.util.ActivityActions;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final ActivityLogService activityLogService;

    public UserResponse getCurrentUser(
            Authentication authentication
    ) {

        User user =
                userRepository
                        .findByEmailAndDeletedFalse(authentication.getName())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        return userMapper.toResponse(user);
    }

    public UserResponse updateProfile(
            Authentication authentication,
            UpdateProfileRequest request
    ) {

        User user =
                userRepository
                        .findByEmailAndDeletedFalse(authentication.getName())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        user.setName(request.getName());

        userRepository.save(user);

        activityLogService.logActivity(
                ActivityActions.PROFILE_UPDATED,
                "USER",
                user.getId(),
                user.getEmail(),
                "User updated profile"
        );

        return userMapper.toResponse(user);
    }

    public UserResponse getUserById(Long id) {

        User user =
                userRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        return userMapper.toResponse(user);
    }

    public Page<UserResponse> searchUsers(
            String keyword,
            Pageable pageable
    ) {

        return userRepository
                .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseAndDeletedFalse(
                        keyword,
                        keyword,
                        pageable
                )
                .map(userMapper::toResponse);
    }

    public UserResponse updateStatus(
            Authentication authentication,
            UpdateStatusRequest request
    ) {

        User user =
                userRepository.findByEmailAndDeletedFalse(authentication.getName())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        user.setStatus(request.getStatus());

        userRepository.save(user);

        activityLogService.logActivity(
//                "STATUS_UPDATED",
                ActivityActions.STATUS_UPDATED,
                "USER",
                user.getId(),
                user.getEmail(),
                "Changed status to " + request.getStatus()
        );

        return userMapper.toResponse(user);
    }

    public UserResponse updateRole(
            Long userId,
            UpdateUserRoleRequest request
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        user.setRole(request.getRole());

        userRepository.save(user);

        activityLogService.logActivity(
//                "ROLE_UPDATED",
                ActivityActions.ROLE_UPDATED,
                "USER",
                user.getId(),
                user.getEmail(),
                "Role changed to " + request.getRole()
        );

        return userMapper.toResponse(user);
    }

    public UserResponse disableUser(
            Long id
    ) {

        User user =
                userRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        user.setDeleted(true);
        user.setDeletedAt(LocalDateTime.now());
        user.setEnabled(false);

        userRepository.save(user);

        activityLogService.logActivity(
//                "USER_DISABLED",
                ActivityActions.USER_DISABLED,
                "USER",
                user.getId(),
                user.getEmail(),
                "User account disabled"
        );

        return userMapper.toResponse(user);
    }

    public Page<UserResponse> getAllUsers(
            Pageable pageable
    ) {

        return userRepository
        .findByDeletedFalse(pageable)
                .map(userMapper::toResponse);
    }
}