package com.search.api.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.system.dto.UserQueryRequest;
import com.search.api.system.dto.UserSaveRequest;
import com.search.common.annotation.Log;
import com.search.common.core.Result;
import com.search.user.entity.SysUser;
import com.search.user.entity.SysUserRole;
import com.search.user.mapper.SysUserMapper;
import com.search.user.mapper.SysUserRoleMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import com.search.api.system.dto.UserInfoResponse;
import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/list")
    @Operation(summary = "用户列表（分页）")
    public Result<Page<SysUser>> list(UserQueryRequest request) {
        Page<SysUser> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<SysUser>()
                .like(StringUtils.hasText(request.getUsername()), SysUser::getUsername, request.getUsername())
                .like(StringUtils.hasText(request.getPhone()), SysUser::getPhone, request.getPhone())
                .eq(request.getStatus() != null, SysUser::getStatus, request.getStatus())
                .eq(request.getDeptId() != null, SysUser::getDeptId, request.getDeptId())
                .orderByDesc(SysUser::getCreateTime);
        return Result.success(userMapper.selectPage(page, queryWrapper));
    }

    @GetMapping("/info")
    @Operation(summary = "获取用户信息")
    public Result<SysUser> info() {
        SysUser user = userMapper.selectById(1L);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取用户详情")
    public Result<SysUser> getById(@PathVariable("id") Long id) {
        SysUser user = userMapper.selectById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

@PostMapping("/add")
    @Operation(summary = "新增用户")
    @Log(title = "用户", businessType = 1)
    public Result<Void> add(@RequestBody UserSaveRequest request) {
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setGender(request.getGender());
        user.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        user.setDeptId(request.getDeptId());
        user.setRemark(request.getRemark());

        Long exists = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
        );
        if (exists > 0) {
            return Result.error("用户名已存在");
        }

        userMapper.insert(user);
        saveRoles(user.getId(), request.getRoleIds());
        return Result.success();
    }

@PutMapping("/edit")
    @Operation(summary = "修改用户")
    @Log(title = "用户", businessType = 2)
    public Result<Void> edit(@RequestBody UserSaveRequest request) {
        SysUser user = new SysUser();
        user.setId(request.getId());
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setGender(request.getGender());
        user.setStatus(request.getStatus());
        user.setDeptId(request.getDeptId());
        user.setRemark(request.getRemark());

        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        userMapper.updateById(user);
        if (request.getRoleIds() != null) {
            saveRoles(user.getId(), request.getRoleIds());
        }
        return Result.success();
    }

@DeleteMapping("/{id}")
    @Operation(summary = "删除用户（逻辑删除）")
    @Log(title = "用户", businessType = 3)
    public Result<Void> delete(@PathVariable("id") Long id) {
        userMapper.deleteById(id);
        return Result.success();
    }

@PostMapping("/resetPwd")
    @Operation(summary = "重置密码")
    @Log(title = "用户", businessType = 2)
    public Result<Void> resetPwd(@RequestParam("id") Long id, @RequestParam("password") String password) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(passwordEncoder.encode(password));
        userMapper.updateById(user);
        return Result.success();
    }

    @PostMapping("/changePwd")
    @Operation(summary = "修改密码")
    @Log(title = "用户管理", businessType = 2)
    public Result<Void> changePwd(@RequestParam("oldPwd") String oldPwd, @RequestParam("newPwd") String newPwd) {
        SysUser user = userMapper.selectById(1L);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!passwordEncoder.matches(oldPwd, user.getPassword())) {
            return Result.error("原密码错误");
        }
        SysUser updateUser = new SysUser();
        updateUser.setId(user.getId());
        updateUser.setPassword(passwordEncoder.encode(newPwd));
        userMapper.updateById(updateUser);
        return Result.success();
    }

    private void saveRoles(Long userId, List<Long> roleIds) {
        deleteRolesByUserId(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        List<SysUserRole> list = roleIds.stream()
                .map(roleId -> {
                    SysUserRole ur = new SysUserRole();
                    ur.setUserId(userId);
                    ur.setRoleId(roleId);
                    return ur;
                })
                .collect(Collectors.toList());
        for (SysUserRole ur : list) {
            userRoleMapper.insert(ur);
        }
    }

    private void deleteRolesByUserId(Long userId) {
        userRoleMapper.delete(
                new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId)
        );
    }
}