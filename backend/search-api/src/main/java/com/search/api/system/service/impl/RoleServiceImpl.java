package com.search.api.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.system.dto.RoleQueryRequest;
import com.search.api.system.dto.RoleSaveRequest;
import com.search.api.system.service.RoleService;
import com.search.user.entity.SysRole;
import com.search.user.entity.SysRoleMenu;
import com.search.user.entity.SysUserRole;
import com.search.user.mapper.SysRoleMapper;
import com.search.user.mapper.SysRoleMenuMapper;
import com.search.user.mapper.SysUserMapper;
import com.search.user.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;

    @Override
    public Page<SysRole> list(RoleQueryRequest request) {
        Page<SysRole> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<SysRole> queryWrapper = new LambdaQueryWrapper<SysRole>()
                .like(StringUtils.hasText(request.getName()), SysRole::getName, request.getName())
                .like(StringUtils.hasText(request.getCode()), SysRole::getCode, request.getCode())
                .eq(request.getStatus() != null, SysRole::getStatus, request.getStatus())
                .orderByAsc(SysRole::getSort);
        return roleMapper.selectPage(page, queryWrapper);
    }

    @Override
    public SysRole getById(Long id) {
        return roleMapper.selectById(id);
    }

    @Override
    public void add(RoleSaveRequest request) {
        Long exists = roleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getCode, request.getCode())
        );
        if (exists > 0) {
            throw new RuntimeException("角色编码已存在");
        }

        SysRole role = new SysRole();
        role.setName(request.getName());
        role.setCode(request.getCode());
        role.setSort(request.getSort());
        role.setDataScope(request.getDataScope());
        role.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        role.setRemark(request.getRemark());

        roleMapper.insert(role);
        saveMenus(role.getId(), request.getMenuIds());
    }

    @Override
    public void edit(RoleSaveRequest request) {
        SysRole role = new SysRole();
        role.setId(request.getId());
        role.setName(request.getName());
        role.setCode(request.getCode());
        role.setSort(request.getSort());
        role.setDataScope(request.getDataScope());
        role.setStatus(request.getStatus());
        role.setRemark(request.getRemark());

        roleMapper.updateById(role);
        if (request.getMenuIds() != null) {
            saveMenus(role.getId(), request.getMenuIds());
        }
    }

    @Override
    public void delete(Long id) {
        roleMapper.deleteById(id);
    }

    @Override
    public List<SysRole> listAll() {
        return roleMapper.selectList(
                new LambdaQueryWrapper<SysRole>()
                        .orderByAsc(SysRole::getSort)
        );
    }

    private void saveMenus(Long roleId, List<Long> menuIds) {
        deleteMenusByRoleId(roleId);
        if (menuIds == null || menuIds.isEmpty()) {
            return;
        }
        List<SysRoleMenu> list = menuIds.stream()
                .map(menuId -> {
                    SysRoleMenu rm = new SysRoleMenu();
                    rm.setRoleId(roleId);
                    rm.setMenuId(menuId);
                    return rm;
                })
                .collect(Collectors.toList());
        for (SysRoleMenu rm : list) {
            roleMenuMapper.insert(rm);
        }
    }

    private void deleteMenusByRoleId(Long roleId) {
        roleMenuMapper.delete(
                new LambdaQueryWrapper<SysRoleMenu>()
                        .eq(SysRoleMenu::getRoleId, roleId)
        );
    }
}