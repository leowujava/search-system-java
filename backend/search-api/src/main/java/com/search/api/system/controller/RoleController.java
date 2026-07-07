package com.search.api.system.controller;

import com.search.api.system.dto.RoleQueryRequest;
import com.search.api.system.dto.RoleSaveRequest;
import com.search.common.annotation.Log;
import com.search.common.core.Result;
import com.search.user.entity.SysRole;
import com.search.api.system.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "角色管理")
@RestController
@RequestMapping("/api/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/list")
    @Operation(summary = "角色列表（分页）")
    public Result<?> list(RoleQueryRequest request) {
        return Result.success(roleService.list(request));
    }

    @GetMapping("/info")
    @Operation(summary = "获取角色信息")
    public Result<SysRole> info() {
        return Result.success(roleService.getById(1L));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取角色详情")
    public Result<SysRole> getById(@PathVariable("id") Long id) {
        return Result.success(roleService.getById(id));
    }

    @PostMapping("/add")
    @Operation(summary = "新增角色")
    @Log(title = "角色", businessType = 1)
    public Result<Void> add(@RequestBody RoleSaveRequest request) {
        roleService.add(request);
        return Result.success();
    }

    @PutMapping("/edit")
    @Operation(summary = "修改角色")
    @Log(title = "角色", businessType = 2)
    public Result<Void> edit(@RequestBody RoleSaveRequest request) {
        roleService.edit(request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色")
    @Log(title = "角色", businessType = 3)
    public Result<Void> delete(@PathVariable("id") Long id) {
        roleService.delete(id);
        return Result.success();
    }

    @GetMapping("/all")
    @Operation(summary = "获取所有角色")
    public Result<List<SysRole>> listAll() {
        return Result.success(roleService.listAll());
    }
}