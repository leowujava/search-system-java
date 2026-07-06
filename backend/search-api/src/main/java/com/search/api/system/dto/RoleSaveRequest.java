package com.search.api.system.dto;

import lombok.Data;

import java.util.List;

@Data
public class RoleSaveRequest {

    private Long id;

    private String name;

    private String code;

    private Integer sort;

    private Integer dataScope;

    private Integer status;

    private String remark;

    private List<Long> menuIds;
}