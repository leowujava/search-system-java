package com.search.api.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.system.dto.RoleQueryRequest;
import com.search.api.system.dto.RoleSaveRequest;
import com.search.common.annotation.Log;
import com.search.common.core.Result;
import com.search.user.entity.SysRole;
import com.search.user.entity.SysRoleMenu;
import com.search.user.entity.SysUserRole;
import com.search.user.mapper.SysRoleMapper;
import com.search.user.mapper.SysRoleMenuMapper;
import com.search.user.mapper.SysUserMapper;
import com.search.user.mapper.SysUserRoleMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "角色管理")
@RestController
@RequestMapping("/api/role")
@RequiredArgsConstructor
public class RoleController {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;

    @GetMapping("/list")
    @Operation(summary = "角色列表（分页）")
    public Result<Page<SysRole>> list(RoleQueryRequest request) {
        Page<SysRole> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<SysRole> queryWrapper = new LambdaQueryWrapper<SysRole>()
                .like(StringUtils.hasText(request.getName()), SysRole::getName, request.getName())
                .like(StringUtils.hasText(request.getCode()), SysRole::getCode, request.getCode())
                .eq(request.getStatus() != null, SysRole::getStatus, request.getStatus())
                .orderByAsc(SysRole::getSort);
        return Result.success(roleMapper.selectPage(page, queryWrapper));
    }

    @GetMapping("/info")
    @Operation(summary = "获取角色信息")
    public Result<SysRole> info() {
        return Result.success(roleMapper.selectById(1L));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取角色详情")
    public Result<SysRole> getById(@PathVariable("id") Long id) {
        return Result.success(roleMapper.selectById(id));
    }

    @PostMapping("/add")
    @Operation(summary = "新增角色")
    @Log(title = "角色", businessType = 1)
    public Result<Void> add(@RequestBody RoleSaveRequest request) {
        SysRole role = new SysRole();
        role.setName(request.getName());
        role.setCode(request.getCode());
        role.setSort(request.getSort());
        role.setDataScope(request.getDataScope());
        role.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        role.setRemark(request.getRemark());

        Long exists = roleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getCode, request.getCode())
        );
        if (exists > 0) {
            return Result.error("角色编码已存在");
        }

        roleMapper.insert(role);
        saveMenus(role.getId(), request.getMenuIds());
        return Result.success();
    }

    @PutMapping("/edit")
    @Operation(summary = "修改角色")
    @Log(title = "角色", businessType = 2)
    public Result<Void> edit(@RequestBody RoleSaveRequest request) {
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
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色")
    @Log(title = "角色", businessType = 3)
    public Result<Void> delete(@PathVariable("id") Long id) {
        roleMapper.deleteById(id);
        return Result.success();
    }

    @GetMapping("/all")
    @Operation(summary = "获取所有角色")
    public Result<List<SysRole>> listAll() {
        List<SysRole> list = roleMapper.selectList(
                new LambdaQueryWrapper<SysRole>()
                        .orderByAsc(SysRole::getSort)
        );
        return Result.success(list);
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