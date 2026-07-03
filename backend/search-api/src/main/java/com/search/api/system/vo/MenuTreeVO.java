package com.search.api.system.vo;

import lombok.Data;

import java.util.List;

@Data
public class MenuTreeVO {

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

    private List<MenuTreeVO> children;
}