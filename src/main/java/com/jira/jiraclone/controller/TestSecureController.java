package com.jira.jiraclone.controller;


import com.jira.jiraclone.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestSecureController {

    @GetMapping("/api/secure")
    public ApiResponse<String> secureApi() {

        return ApiResponse.<String>builder()
                .success(true)
                .message("Secure API accessed")
                .data("JWT Authentication Working")
                .build();
    }
}
