package com.search.api.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.system.dto.RoleQueryRequest;
import com.search.api.system.dto.RoleSaveRequest;
import com.search.user.entity.SysRole;

import java.util.List;

public interface RoleService {

    Page<SysRole> list(RoleQueryRequest request);

    SysRole getById(Long id);

    void add(RoleSaveRequest request);

    void edit(RoleSaveRequest request);

    void delete(Long id);

    List<SysRole> listAll();
}