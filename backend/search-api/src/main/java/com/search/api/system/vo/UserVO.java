package com.search.api.system.vo;

import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class UserVO {

    private Long id;

    private String username;

    private String nickname;

    private String email;

    private String phone;

    private Integer gender;

    private String avatar;

    private Integer status;

    private Long deptId;

    private List<Long> roleIds;

    private Set<String> permissions;

    private String createBy;

    private String createTime;

    private String genderLabel;

    private String statusLabel;
}