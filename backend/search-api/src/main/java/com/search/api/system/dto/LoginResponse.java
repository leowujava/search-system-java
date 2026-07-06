package com.search.api.system.dto;

import com.search.api.system.vo.MenuTreeVO;
import com.search.api.system.vo.UserVO;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
public class LoginResponse {

    private String token;

    private String refreshToken;

    private UserVO user;

    private List<String> roles;

    private Set<String> permissions;

    private List<MenuTreeVO> menus;

    public LoginResponse(String token, String refreshToken, UserVO user, List<String> roles, Set<String> permissions) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.user = user;
        this.roles = roles;
        this.permissions = permissions;
    }
}