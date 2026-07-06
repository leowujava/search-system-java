package com.search.api.system.controller;

import com.search.api.system.dto.LoginRequest;
import com.search.api.system.dto.LoginResponse;
import com.search.api.system.dto.UserInfoResponse;
import com.search.api.system.service.AuthService;
import com.search.common.core.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证管理")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新Token")
    public Result<LoginResponse> refresh(@RequestParam String refreshToken) {
        return Result.success(null);
    }

    @GetMapping("/info")
    @Operation(summary = "获取用户信息")
    public Result<UserInfoResponse> getUserInfo() {
        return Result.success(authService.getUserInfo(1L));
    }
}