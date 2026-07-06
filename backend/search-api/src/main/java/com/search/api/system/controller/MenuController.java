package com.search.api.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.search.api.system.vo.IconItemVO;
import com.search.api.system.vo.MenuTreeVO;
import com.search.common.core.Result;
import com.search.user.entity.SysMenu;
import com.search.user.mapper.SysMenuMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@Tag(name = "菜单管理")
@RestController
@RequestMapping("/api/menu")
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
    public Result<Void> delete(@PathVariable("id") Long id) {
        menuMapper.deleteById(id);
        return Result.success();
    }

    @GetMapping("/treeByPermission")
    @Operation(summary = "根据权限码获取菜单列表")
    public Result<List<MenuTreeVO>> listByPermission() {
        List<SysMenu> menus = menuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>()
                        .eq(SysMenu::getDelFlag, 0)
                        .isNotNull(SysMenu::getPermission)
                        .eq(SysMenu::getType, 0)
                        .orderByAsc(SysMenu::getSort)
        );
        List<MenuTreeVO> tree = buildTree(menus);
        return Result.success(tree);
    }

    @GetMapping("/icons")
    @Operation(summary = "获取可用图标列表")
    public Result<List<IconItemVO>> listIcons() {
        String[] iconNames = {
            "arrow-left", "arrow-right", "arrow-up", "arrow-down",
            "zoom-in", "zoom-out", "refresh", "refresh-right", "refresh-left",
            "unlock", "lock", "view", "hide",
            "search", "mic", "microphone", "picture", "camera", "video-camera",
            "phone", "message", "chat-dot-round", "service",
            "money", "credit-card", "wallet", "present", "gift",
            "data-board", "data-analysis", "computing", "setting", "tools",
            "edit", "edit-pen", "edit-tag",
            "document", "document-copy", "document-checked", "document-add",
            "folder", "folder-opened", "folder-delete",
            "upload", "download", "management",
            "user", "user-filled", "user-group", "user-remove", "avatar", "avatar-filled",
            "check", "circle-check", "circle-plus",
            "success-filled", "warning-filled", "circle-close", "close",
            "loading", "circle-check-filled", "remove-filled",
            "warning", "info-filled", "question",
            "bell", "message-square", "messages", "sms", "bell-filled",
            "coin", "pie-chart", "list", "operation", "app-store",
            "open", "share", "link",
            "delete", "delete-filled", "delete-off",
            "camera-photo", "camera-all", "snapshot",
            "notebook", "thread", "fold", "expand",
            "brush", "brush-filled", "medal",
            "trend-charts", "shopping-cart", "shopping-cart-top",
            "goods", "sell-fair", "shop", "shop-stall",
            "reply", "notification", "notification-center",
            "chat-line-square", "chat-dot-line", "chat-line-round",
            "question-filled", "lightning",
            "printer", "calculator", "recompose", "guide",
            "location", "location-information", "map-location", "place", "location-off",
            "key", "trophy", "trophy-base", "badge",
            "crown", "crown-filled", "histogram",
            "clock", "clock-fill",
            "star", "star-filled",
            "back", "right", "bottom", "sort", "sort-up", "sort-down", "rank",
            "car", "car-filled", "truck", "van-bike", "bicycle",
            "full-screen", "full-screen-exit", "stop", "enter",
            "funnel", "filter", "unlink",
            "copy-document", "reuse", "add",
            "more", "more-filled",
            "download-filled", "qrcode", "cellphone", "pc",
            "audio", "video-play", "video-pause",
            "reader", "reading", "book",
            "house", "house-filled",
            "telephone", "telephone-filled",
            "email", "email-filled",
            "menu", "close", "check"
        };
        List<IconItemVO> icons = Arrays.stream(iconNames)
                .map(name -> new IconItemVO(name))
                .collect(java.util.stream.Collectors.toList());
        return Result.success(icons);
    }

    private List<MenuTreeVO> buildTree(List<SysMenu> menus) {
        return menus.stream()
                .filter(m -> m.getParentId() == null || m.getParentId() == 0L)
                .map(this::convertMenuTreeVO)
                .peek(m -> m.setChildren(buildChildren(m.getId(), menus)))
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