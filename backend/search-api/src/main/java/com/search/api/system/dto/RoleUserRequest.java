package com.search.api.system.dto;

import lombok.Data;

import java.util.List;

@Data
public class RoleUserRequest {

    private Long roleId;

    private List<Long> userIds;
}