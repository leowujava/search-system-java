package com.search.api.log.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.common.PageRequest;
import com.search.api.log.dto.LoginLogQueryRequest;
import com.search.api.log.entity.LoginLog;
import com.search.api.log.mapper.LoginLogMapper;
import com.search.common.core.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;

@Tag(name = "登录日志监控")
@RestController
@RequestMapping("/api/monitor/loginlog")
@RequiredArgsConstructor
public class LoginLogController {

    private final LoginLogMapper loginLogMapper;

    @GetMapping("/list")
    @Operation(summary = "登录日志列表（分页）")
    public Result<Page<LoginLog>> list(LoginLogQueryRequest request) {
        var page = new Page<LoginLog>(request.getPageNum(), request.getPageSize());
        var queryWrapper = new LambdaQueryWrapper<LoginLog>()
                .like(StringUtils.hasText(request.getLoginName()), LoginLog::getLoginName, request.getLoginName())
                .eq(StringUtils.hasText(request.getStatus()), LoginLog::getStatus, request.getStatus())
                .like(StringUtils.hasText(request.getIpaddr()), LoginLog::getIpaddr, request.getIpaddr())
                .orderByDesc(LoginLog::getCreateTime);
        return Result.success(loginLogMapper.selectPage(page, queryWrapper));
    }

    @GetMapping("/statistics")
    @Operation(summary = "登录日志统计")
    public Result<Map<String, Object>> statistics() {
        Map<String, Object> result = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        List<LoginLog> allRecords = loginLogMapper.selectList(new LambdaQueryWrapper<LoginLog>().orderByDesc(LoginLog::getCreateTime));

        long todayCount = allRecords.stream()
                .filter(log -> log.getCreateTime() != null && log.getCreateTime().toLocalDate().equals(today))
                .count();

        long successCount = 0;
        long failCount = 0;
        for (LoginLog log : allRecords) {
            if ("0".equals(log.getStatus())) {
                successCount++;
            } else if ("1".equals(log.getStatus())) {
                failCount++;
            }
        }

        result.put("todayCount", todayCount);
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("total", allRecords.size());
        return Result.success(result);
    }
}