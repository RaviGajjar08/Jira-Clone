package com.jira.jiraclone.dto;



import com.jira.jiraclone.entity.UserStatus;
import lombok.Data;

@Data
public class UpdateStatusRequest {

    private UserStatus status;
}
