package com.search.api.system.service;

import com.search.api.system.dto.LoginRequest;
import com.search.api.system.dto.LoginResponse;
import com.search.api.system.dto.UserInfoResponse;
import com.search.api.system.vo.MenuTreeVO;

import java.util.List;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    void logout();

    UserInfoResponse getUserInfo(Long userId);

    List<MenuTreeVO> getMenuTree(Long userId);
}