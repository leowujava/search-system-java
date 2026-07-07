package com.search.api.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.system.dto.UserQueryRequest;
import com.search.api.system.dto.UserSaveRequest;
import com.search.api.system.service.UserService;
import com.search.common.core.BizException;
import com.search.common.enums.ErrorCode;
import com.search.user.entity.SysUser;
import com.search.user.entity.SysUserRole;
import com.search.user.mapper.SysUserMapper;
import com.search.user.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Page<SysUser> list(UserQueryRequest request) {
        Page<SysUser> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<SysUser>()
                .like(StringUtils.hasText(request.getUsername()), SysUser::getUsername, request.getUsername())
                .like(StringUtils.hasText(request.getPhone()), SysUser::getPhone, request.getPhone())
                .eq(request.getStatus() != null, SysUser::getStatus, request.getStatus())
                .eq(request.getDeptId() != null, SysUser::getDeptId, request.getDeptId())
                .orderByDesc(SysUser::getCreateTime);
        return userMapper.selectPage(page, queryWrapper);
    }

    @Override
    public SysUser info() {
        SysUser user = userMapper.selectById(1L);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public SysUser getById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public void add(UserSaveRequest request) {
        Long exists = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
        );
        if (exists > 0) {
            throw new BizException(ErrorCode.DATA_INTEGRITY_ERROR);
        }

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

        userMapper.insert(user);
        saveRoles(user.getId(), request.getRoleIds());
    }

    @Override
    public void edit(UserSaveRequest request) {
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
    }

    @Override
    public void delete(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    public void resetPwd(Long id, String password) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(passwordEncoder.encode(password));
        userMapper.updateById(user);
    }

    @Override
    public void changePwd(String oldPwd, String newPwd) {
        SysUser user = userMapper.selectById(1L);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        if (!passwordEncoder.matches(oldPwd, user.getPassword())) {
            throw new BizException(ErrorCode.PASSWORD_ERROR);
        }
        SysUser updateUser = new SysUser();
        updateUser.setId(user.getId());
        updateUser.setPassword(passwordEncoder.encode(newPwd));
        userMapper.updateById(updateUser);
    }

    @Override
    public List<Long> getRoleIds(Long userId) {
        return userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId)
        ).stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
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