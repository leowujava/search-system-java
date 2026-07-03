package com.search.api.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.search.api.system.vo.MenuTreeVO;
import com.search.common.core.Result;
import com.search.user.entity.SysMenu;
import com.search.user.mapper.SysMenuMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "菜单管理")
@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
public class MenuController {

    private final SysMenuMapper menuMapper;

    @GetMapping("/list")
    @Operation(summary = "获取所有菜单列表（扁平）")
    public Result<List<SysMenu>> list() {
        List<SysMenu> menus = menuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>()
                        .eq(SysMenu::getDelFlag, 0)
                        .orderByAsc(SysMenu::getSort)
        );
        return Result.success(menus);
    }

    @GetMapping("/tree")
    @Operation(summary = "获取菜单树")
    public Result<List<MenuTreeVO>> tree() {
        List<SysMenu> menus = menuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>()
                        .eq(SysMenu::getDelFlag, 0)
                        .orderByAsc(SysMenu::getSort)
        );
        List<MenuTreeVO> tree = buildTree(menus);
        return Result.success(tree);
    }

    @PostMapping("/add")
    @Operation(summary = "新增菜单")
    public Result<Void> add(@RequestBody SysMenu menu) {
        menuMapper.insert(menu);
        return Result.success();
    }

    @PutMapping("/edit")
    @Operation(summary = "修改菜单")
    public Result<Void> edit(@RequestBody SysMenu menu) {
        menuMapper.updateById(menu);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除菜单（逻辑删除）")
    public Result<Void> delete(@PathVariable Long id) {
        menuMapper.deleteById(id);
        return Result.success();
    }

    @GetMapping(value = "/treeByPermission")
    @Operation(summary = "根据权限码获取菜单列表")
    public Result<List<MenuTreeVO>> listByPermission() {
        List<SysMenu> menus = menuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>()
                        .eq(SysMenu::getDelFlag, 0)
                        .isNotNull(SysMenu::getPermission)
                        .eq(SysMenu::getType, 0)
        );
        return Result.success(menus.stream()
                .map(this::convertMenuTreeVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    private List<MenuTreeVO> buildTree(List<SysMenu> menus) {
        return menus.stream()
                .filter(m -> m.getParentId() == null || m.getParentId() == 0)
                .map(this::convertMenuTreeVO)
                .peek(m -> m.setChildren(buildChildren(0, menus)))
                .collect(java.util.stream.Collectors.toList());
    }

    private List<MenuTreeVO> buildChildren(Long parentId, List<SysMenu> menus) {
        return menus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .map(this::convertMenuTreeVO)
                .peek(m -> m.setChildren(buildChildren(m.getId(), menus)))
                .collect(java.util.stream.Collectors.toList());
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