package com.jira.jiraclone.controller;

import com.jira.jiraclone.dto.*;
import com.jira.jiraclone.response.ApiResponse;
import com.jira.jiraclone.response.PagedResponse;
import com.jira.jiraclone.service.ActivityLogService;
import com.jira.jiraclone.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ActivityLogService activityLogService;

    @GetMapping("/me")
    public ApiResponse<UserResponse> me(
            Authentication authentication
    ) {

        return ApiResponse.<UserResponse>builder()
                .success(true)
                .code("SUCCESS")
                .message("Profile fetched successfully")
                .data(
                        userService.getCurrentUser(
                                authentication
                        )
                )
                .build();
    }

    @PutMapping("/profile")
    public ApiResponse<UserResponse> updateProfile(
            Authentication authentication,
            @Valid
            @RequestBody
            UpdateProfileRequest request
    ) {

        return ApiResponse.<UserResponse>builder()
                .success(true)
                .code("SUCCESS")
                .message("Profile updated successfully")
                .data(
                        userService.updateProfile(
                                authentication,
                                request
                        )
                )
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<UserResponse> getUser(
            @PathVariable Long id
    ) {

        return ApiResponse.<UserResponse>builder()
                .success(true)
                .code("SUCCESS")
                .message("User fetched successfully")
                .data(
                        userService.getUserById(id)
                )
                .build();
    }

    @GetMapping("/search")
    public ApiResponse<Page<UserResponse>> searchUsers(

            @RequestParam String keyword,

            @PageableDefault(
                    size = 10
            )
            Pageable pageable
    ) {

        return ApiResponse
                .<Page<UserResponse>>builder()
                .success(true)
                .code("SUCCESS")
                .message("Users fetched")
                .data(
                        userService.searchUsers(
                                keyword,
                                pageable
                        )
                )
                .build();
    }

    @PutMapping("/status")
    public ApiResponse<UserResponse> updateStatus(

            Authentication authentication,

            @RequestBody
            UpdateStatusRequest request
    ) {

        return ApiResponse
                .<UserResponse>builder()
                .success(true)
                .code("SUCCESS")
                .message("Status updated")
                .data(
                        userService.updateStatus(
                                authentication,
                                request
                        )
                )
                .build();
    }

    @PutMapping("/{id}/role")
    public ApiResponse<UserResponse> updateRole(

            @PathVariable Long id,

            @RequestBody
            UpdateUserRoleRequest request
    ) {

        return ApiResponse
                .<UserResponse>builder()
                .success(true)
                .code("SUCCESS")
                .message("Role updated")
                .data(
                        userService.updateRole(
                                id,
                                request
                        )
                )
                .build();
    }

    @PutMapping("/{id}/disable")
    public ApiResponse<UserResponse>
    disableUser(
            @PathVariable Long id
    ) {

        return ApiResponse
                .<UserResponse>builder()
                .success(true)
                .code("SUCCESS")
                .message("User disabled")
                .data(
                        userService.disableUser(id)
                )
                .build();
    }

    @GetMapping
    public ApiResponse<Page<UserResponse>>
    allUsers(

            @PageableDefault(
                    size = 20
            )
            Pageable pageable
    ) {

        return ApiResponse
                .<Page<UserResponse>>builder()
                .success(true)
                .code("SUCCESS")
                .message("Users fetched")
                .data(
                        userService.getAllUsers(
                                pageable
                        )
                )
                .build();
    }

    @GetMapping("/activity")
    public ApiResponse<PagedResponse<ActivityLogResponse>> getHistory(

            @RequestParam String entityType,

            @RequestParam Long entityId,

            @PageableDefault(size = 20)
            Pageable pageable
    ) {

        return ApiResponse
                .<PagedResponse<ActivityLogResponse>>builder()
                .success(true)
                .code("SUCCESS")
                .message("History fetched")
                .data(
                        activityLogService.getEntityHistory(
                                entityType,
                                entityId,
                                pageable
                        )
                )
                .build();
    }
}