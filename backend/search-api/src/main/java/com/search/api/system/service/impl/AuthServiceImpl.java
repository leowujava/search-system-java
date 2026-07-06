package com.search.api.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.search.api.system.dto.LoginRequest;
import com.search.api.system.dto.LoginResponse;
import com.search.api.system.dto.UserInfoResponse;
import com.search.api.system.service.AuthService;
import com.search.api.system.vo.MenuTreeVO;
import com.search.api.system.vo.UserVO;
import com.search.common.core.BizException;
import com.search.common.enums.ErrorCode;
import com.search.common.security.JwtUtils;
import com.search.user.entity.*;
import com.search.user.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginResponse login(LoginRequest request) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
                        .eq(SysUser::getDelFlag, 0)
        );
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        if (user.getStatus() == 0) {
            throw new BizException(ErrorCode.USER_DISABLED);
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.PASSWORD_ERROR);
        }

        String token = jwtUtils.createToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtils.createRefreshToken(user.getUsername());

        List<SysRole> roles = roleMapper.selectList(
                new LambdaQueryWrapper<SysRole>()
                        .inSql(SysRole::getId,
                                "SELECT role_id FROM sys_user_role WHERE user_id = " + user.getId())
        );
        List<String> roleNames = roles.stream()
                .map(SysRole::getCode)
                .collect(Collectors.toList());

        Set<String> permissions;
        List<Long> roleIds = roles.stream().map(SysRole::getId).collect(Collectors.toList());
        if (roleIds.isEmpty()) {
            permissions = Collections.emptySet();
        } else {
            List<Long> menuIds = roleMenuMapper.selectList(
                    new LambdaQueryWrapper<SysRoleMenu>()
                            .in(SysRoleMenu::getRoleId, roleIds)
            ).stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList());

            List<SysMenu> menus = menuMapper.selectList(
                    new LambdaQueryWrapper<SysMenu>()
                            .in(SysMenu::getId, menuIds)
                            .isNotNull(SysMenu::getPermission)
            );

            permissions = menus.stream()
                    .map(SysMenu::getPermission)
                    .filter(p -> p != null && !p.isEmpty())
                    .collect(Collectors.toSet());
        }

        UserVO userVO = convertUserVO(user, roleIds);

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setRefreshToken(refreshToken);
        response.setUser(userVO);
        response.setRoles(roleNames);
        response.setPermissions(permissions);

        List<MenuTreeVO> menuTree = getMenuTree(user.getId());
        response.setMenus(menuTree);

        userMapper.updateById(user);

        return response;
    }

    @Override
    public void logout() {
    }

    @Override
    public UserInfoResponse getUserInfo(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        List<SysRole> roles = roleMapper.selectList(
                new LambdaQueryWrapper<SysRole>()
                        .inSql(SysRole::getId,
                                "SELECT role_id FROM sys_user_role WHERE user_id = " + userId)
        );

        List<String> roleNames = roles.stream()
                .map(SysRole::getCode)
                .collect(Collectors.toList());

        Set<String> permissions;
        List<Long> roleIds = roles.stream().map(SysRole::getId).collect(Collectors.toList());
        if (roleIds.isEmpty()) {
            permissions = Collections.emptySet();
        } else {
            List<Long> menuIds = roleMenuMapper.selectList(
                    new LambdaQueryWrapper<SysRoleMenu>()
                            .in(SysRoleMenu::getRoleId, roleIds)
            ).stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList());

            List<SysMenu> menus = menuMapper.selectList(
                    new LambdaQueryWrapper<SysMenu>()
                            .in(SysMenu::getId, menuIds)
                            .isNotNull(SysMenu::getPermission)
            );

            permissions = menus.stream()
                    .map(SysMenu::getPermission)
                    .filter(p -> p != null && !p.isEmpty())
                    .collect(Collectors.toSet());
        }

        UserVO userVO = convertUserVO(user, roleIds);

        UserInfoResponse response = new UserInfoResponse();
        response.setUser(userVO);
        response.setRoles(roleNames);
        response.setPermissions(permissions);
        response.setMenus(getMenuTree(userId));

        return response;
    }

    @Override
    public List<MenuTreeVO> getMenuTree(Long userId) {
        List<SysRole> roles = roleMapper.selectList(
                new LambdaQueryWrapper<SysRole>()
                        .inSql(SysRole::getId,
                                "SELECT role_id FROM sys_user_role WHERE user_id = " + userId)
        );

        List<Long> roleIds = roles.stream().map(SysRole::getId).collect(Collectors.toList());
        if (roleIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> menuIds = roleMenuMapper.selectList(
                new LambdaQueryWrapper<SysRoleMenu>()
                        .in(SysRoleMenu::getRoleId, roleIds)
        ).stream().map(SysRoleMenu::getMenuId).distinct().collect(Collectors.toList());

        List<SysMenu> menus = menuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>()
                        .in(SysMenu::getId, menuIds)
                        .eq(SysMenu::getDelFlag, 0)
                        .orderByAsc(SysMenu::getSort)
        );

        return buildMenuTree(menus);
    }

    private UserVO convertUserVO(SysUser user, List<Long> roleIds) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setGender(user.getGender());
        vo.setAvatar(user.getAvatar());
        vo.setStatus(user.getStatus());
        vo.setDeptId(user.getDeptId());
        vo.setRoleIds(roleIds);
        vo.setCreateBy(user.getCreateBy());
        vo.setCreateTime(user.getCreateTime() != null ? user.getCreateTime().toString() : null);

        if (user.getGender() != null) {
            vo.setGenderLabel(user.getGender() == 1 ? "男" : "女");
        }
        if (user.getStatus() != null) {
            vo.setStatusLabel(user.getStatus() == 1 ? "正常" : "停用");
        }

        return vo;
    }

    private List<MenuTreeVO> buildMenuTree(List<SysMenu> menus) {
        return menus.stream()
                .filter(m -> m.getParentId() == null || m.getParentId() == 0L)
                .map(m -> convertMenuTreeVO(m))
                .peek(m -> m.setChildren(buildChildren(m.getId(), menus)))
                .sorted(Comparator.comparing(MenuTreeVO::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    private List<MenuTreeVO> buildChildren(Long parentId, List<SysMenu> menus) {
        return menus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .map(m -> convertMenuTreeVO(m))
                .peek(m -> m.setChildren(buildChildren(m.getId(), menus)))
                .sorted(Comparator.comparing(MenuTreeVO::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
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