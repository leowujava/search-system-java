package com.search.api.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.search.api.system.dto.MenuQueryRequest;
import com.search.api.system.dto.MenuSaveRequest;
import com.search.api.system.vo.MenuTreeVO;
import com.search.user.entity.SysMenu;
import com.search.user.mapper.SysMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements com.search.api.system.service.MenuService {

    private final SysMenuMapper menuMapper;

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<SysMenu> list(MenuQueryRequest request) {
        if (request == null) {
            request = new MenuQueryRequest();
        }
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<SysMenu> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<SysMenu> queryWrapper = new LambdaQueryWrapper<SysMenu>()
                .like(request.getName() != null && !request.getName().isEmpty(), SysMenu::getName, request.getName())
                .eq(request.getParentId() != null && request.getParentId() != 0, SysMenu::getParentId, request.getParentId())
                .orderByAsc(SysMenu::getSort);
        return menuMapper.selectPage(page, queryWrapper);
    }

    @Override
    public SysMenu getById(Long id) {
        return menuMapper.selectById(id);
    }

    @Override
    public void add(MenuSaveRequest request) {
        SysMenu menu = new SysMenu();
        menu.setParentId(request.getParentId());
        menu.setName(request.getName());
        menu.setPath(request.getPath());
        menu.setComponent(request.getComponent());
        menu.setRedirect(request.getRedirect());
        menu.setPermission(request.getPermission());
        menu.setIcon(request.getIcon());
        menu.setSort(request.getSort());
        menu.setType(request.getType());
        menu.setVisible(request.getVisible());
        menu.setRemark(request.getRemark());
        menuMapper.insert(menu);
    }

    @Override
    public void edit(MenuSaveRequest request) {
        SysMenu menu = new SysMenu();
        menu.setId(request.getId());
        menu.setParentId(request.getParentId());
        menu.setName(request.getName());
        menu.setPath(request.getPath());
        menu.setComponent(request.getComponent());
        menu.setRedirect(request.getRedirect());
        menu.setPermission(request.getPermission());
        menu.setIcon(request.getIcon());
        menu.setSort(request.getSort());
        menu.setType(request.getType());
        menu.setVisible(request.getVisible());
        menu.setRemark(request.getRemark());
        menuMapper.updateById(menu);
    }

    @Override
    public void delete(Long id) {
        menuMapper.deleteById(id);
    }

    @Override
    public List<MenuTreeVO> getMenuTree() {
        List<SysMenu> menus = menuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>()
                        .eq(SysMenu::getDelFlag, 0)
                        .orderByAsc(SysMenu::getSort)
        );
        return buildTree(menus);
    }

    private List<MenuTreeVO> buildTree(List<SysMenu> menus) {
        return menus.stream()
                .filter(m -> m.getParentId() == null || m.getParentId() == 0L)
                .map(this::convertMenuTreeVO)
                .peek(m -> m.setChildren(buildChildren(m.getId(), menus)))
                .collect(Collectors.toList());
    }

    private List<MenuTreeVO> buildChildren(Long parentId, List<SysMenu> menus) {
        return menus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .map(this::convertMenuTreeVO)
                .peek(m -> m.setChildren(buildChildren(m.getId(), menus)))
                .collect(Collectors.toList());
    }

    private MenuTreeVO convertMenuTreeVO(SysMenu menu) {
        MenuTreeVO vo = new MenuTreeVO();
        vo.setId(menu.getId());
        vo.setParentId(menu.getParentId());
        vo.setName(menu.getName());
        vo.setPath(menu.getPath());
        vo.setComponent(menu.getComponent());
        vo.setRedirect(menu.getRedirect());
        vo.setPermission(menu.getPermission());
        vo.setIcon(menu.getIcon());
        vo.setSort(menu.getSort());
        vo.setType(menu.getType());
        vo.setVisible(menu.getVisible());
        return vo;
    }
}