package com.search.api.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.system.dto.MenuQueryRequest;
import com.search.api.system.dto.MenuSaveRequest;
import com.search.api.system.vo.MenuTreeVO;
import com.search.user.entity.SysMenu;

import java.util.List;

public interface MenuService {

    Page<SysMenu> list(MenuQueryRequest request);

    SysMenu getById(Long id);

    void add(MenuSaveRequest request);

    void edit(MenuSaveRequest request);

    void delete(Long id);

    List<MenuTreeVO> getMenuTree();
}