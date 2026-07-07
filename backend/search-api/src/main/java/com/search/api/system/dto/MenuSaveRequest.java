package com.search.api.system.dto;

import lombok.Data;

@Data
public class MenuSaveRequest {
    private Long id;
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private String redirect;
    private String permission;
    private String icon;
    private Integer sort;
    private Integer type;
    private Integer visible;
    private String remark;
}