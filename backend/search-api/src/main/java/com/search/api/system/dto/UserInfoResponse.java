package com.search.api.system.dto;

import com.search.api.system.vo.MenuTreeVO;
import com.search.api.system.vo.UserVO;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class UserInfoResponse {

    private UserVO user;

    private List<String> roles;

    private Set<String> permissions;

    private List<MenuTreeVO> menus;
}