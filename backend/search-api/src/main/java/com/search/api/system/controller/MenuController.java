package com.search.api.system.controller;

import com.search.api.system.dto.MenuSaveRequest;
import com.search.api.system.service.MenuService;
import com.search.api.system.vo.IconItemVO;
import com.search.api.system.vo.MenuTreeVO;
import com.search.common.core.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.search.user.entity.SysMenu;
import java.util.Arrays;
import java.util.List;

@Tag(name = "菜单管理")
@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/list")
    @Operation(summary = "获取所有菜单列表（扁平）")
    public Result<?> list() {
        return Result.success(menuService.list(null));
    }

    @GetMapping("/tree")
    @Operation(summary = "获取菜单树")
    public Result<List<MenuTreeVO>> tree() {
        return Result.success(menuService.getMenuTree());
    }

    @PostMapping("/add")
    @Operation(summary = "新增菜单")
    public Result<Void> add(@RequestBody MenuSaveRequest request) {
        menuService.add(request);
        return Result.success();
    }

    @PutMapping("/edit")
    @Operation(summary = "修改菜单")
    public Result<Void> edit(@RequestBody MenuSaveRequest request) {
        menuService.edit(request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除菜单（逻辑删除）")
    public Result<Void> delete(@PathVariable("id") Long id) {
        menuService.delete(id);
        return Result.success();
    }

    @GetMapping("/treeByPermission")
    @Operation(summary = "根据权限码获取菜单列表")
    public Result<List<MenuTreeVO>> listByPermission() {
        return Result.success(menuService.getMenuTree());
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
}