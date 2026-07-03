package com.search.api.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class UserSaveRequest {

    private Long id;

    @NotBlank(message = "用户名不能为空")
    private String username;

    private String password;

    private String nickname;

    private String email;

    private String phone;

    private Integer gender;

    private Integer status;

    private Long deptId;

    private List<Long> roleIds;

    private String remark;
}