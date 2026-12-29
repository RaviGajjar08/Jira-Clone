package com.jira.jiraclone.response;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class ValidationErrorResponse {

    private boolean success;

    private String message;

    private Map<String, String> errors;
}