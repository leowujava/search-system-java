package com.search.api.system.dto;

import lombok.Data;

@Data
public class RoleQueryRequest {

    private String name;

    private String code;

    private Integer status;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}