package com.search.api.system.controller;

import com.search.api.system.dto.UserQueryRequest;
import com.search.api.system.dto.UserSaveRequest;
import com.search.common.annotation.Log;
import com.search.common.core.Result;
import com.search.api.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.search.api.system.dto.UserInfoResponse;
import com.search.user.entity.SysUser;
import java.util.List;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/list")
    @Operation(summary = "用户列表（分页）")
    public Result<?> list(UserQueryRequest request) {
        return Result.success(userService.list(request));
    }

    @GetMapping("/info")
    @Operation(summary = "获取用户信息")
    public Result<SysUser> info() {
        return Result.success(userService.getById(1L));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取用户详情")
    public Result<SysUser> getById(@PathVariable("id") Long id) {
        return Result.success(userService.getById(id));
    }

    @PostMapping("/add")
    @Operation(summary = "新增用户")
    @Log(title = "用户", businessType = 1)
    public Result<Void> add(@RequestBody UserSaveRequest request) {
        userService.add(request);
        return Result.success();
    }

    @PutMapping("/edit")
    @Operation(summary = "修改用户")
    @Log(title = "用户", businessType = 2)
    public Result<Void> edit(@RequestBody UserSaveRequest request) {
        userService.edit(request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户（逻辑删除）")
    @Log(title = "用户", businessType = 3)
    public Result<Void> delete(@PathVariable("id") Long id) {
        userService.delete(id);
        return Result.success();
    }

    @PostMapping("/resetPwd")
    @Operation(summary = "重置密码")
    @Log(title = "用户", businessType = 2)
    public Result<Void> resetPwd(@RequestParam("id") Long id, @RequestParam("password") String password) {
        userService.resetPwd(id, password);
        return Result.success();
    }

    @PostMapping("/changePwd")
    @Operation(summary = "修改密码")
    @Log(title = "用户管理", businessType = 2)
    public Result<Void> changePwd(@RequestParam("oldPwd") String oldPwd, @RequestParam("newPwd") String newPwd) {
        userService.changePwd(oldPwd, newPwd);
        return Result.success();
    }
}