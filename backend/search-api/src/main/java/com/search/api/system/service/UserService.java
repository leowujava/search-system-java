package com.search.api.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.system.dto.UserQueryRequest;
import com.search.api.system.dto.UserSaveRequest;
import com.search.user.entity.SysUser;

import java.util.List;

public interface UserService {

    Page<SysUser> list(UserQueryRequest request);

    SysUser getById(Long id);

    SysUser info();

    void add(UserSaveRequest request);

    void edit(UserSaveRequest request);

    void delete(Long id);

    void resetPwd(Long id, String password);

    void changePwd(String oldPwd, String newPwd);

    List<Long> getRoleIds(Long userId);
}