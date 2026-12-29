package com.jira.jiraclone.dto;

import com.jira.jiraclone.entity.Role;
import lombok.Data;

@Data
public class UpdateUserRoleRequest {

    private Role role;
}
