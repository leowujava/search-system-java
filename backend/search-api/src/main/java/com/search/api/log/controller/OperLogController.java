package com.search.api.log.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.log.dto.OperLogQueryRequest;
import com.search.api.log.entity.OperLog;
import com.search.api.log.mapper.OperLogMapper;
import com.search.common.core.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "操作日志监控")
@RestController
@RequestMapping("/api/monitor/operlog")
@RequiredArgsConstructor
public class OperLogController {

    private final OperLogMapper operLogMapper;

    @GetMapping("/list")
    @Operation(summary = "操作日志列表（分页）")
    public Result<Page<OperLog>> list(OperLogQueryRequest request) {
        var page = new Page<OperLog>(request.getPageNum(), request.getPageSize());
        var queryWrapper = new LambdaQueryWrapper<OperLog>()
                .like(StringUtils.hasText(request.getTitle()), OperLog::getTitle, request.getTitle())
                .like(StringUtils.hasText(request.getOperName()), OperLog::getOperName, request.getOperName())
                .eq(StringUtils.hasText(request.getStatus()), OperLog::getStatus, request.getStatus())
                .eq(StringUtils.hasText(request.getBusinessType()), OperLog::getBusinessType, request.getBusinessType())
                .orderByDesc(OperLog::getCreateTime);
        return Result.success(operLogMapper.selectPage(page, queryWrapper));
    }

    @PostMapping("/export")
    @Operation(summary = "导出操作日志")
    public Result<List<OperLog>> export(OperLogQueryRequest request) {
        var queryWrapper = new LambdaQueryWrapper<OperLog>()
                .like(StringUtils.hasText(request.getTitle()), OperLog::getTitle, request.getTitle())
                .like(StringUtils.hasText(request.getOperName()), OperLog::getOperName, request.getOperName())
                .eq(StringUtils.hasText(request.getStatus()), OperLog::getStatus, request.getStatus())
                .orderByDesc(OperLog::getCreateTime);
        return Result.success(operLogMapper.selectList(queryWrapper));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除操作日志")
    public Result<Void> delete(@PathVariable("id") Long id) {
        operLogMapper.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/clean")
    @Operation(summary = "清理操作日志")
    public Result<Void> clean() {
        operLogMapper.delete(null);
        return Result.success();
    }

    @GetMapping("/statistics")
    @Operation(summary = "操作日志统计")
    public Result<Map<String, Object>> statistics() {
        Map<String, Object> map = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        List<OperLog> allRecords = operLogMapper.selectList(new LambdaQueryWrapper<OperLog>().orderByDesc(OperLog::getCreateTime));

        long todayCount = allRecords.stream()
                .filter(log -> log.getCreateTime() != null && log.getCreateTime().toLocalDate().equals(today))
                .count();

        long successCount = allRecords.stream()
                .filter(log -> "0".equals(log.getStatus()))
                .count();

        long failCount = allRecords.stream()
                .filter(log -> "1".equals(log.getStatus()))
                .count();

        Map<String, Long> typeMap = allRecords.stream()
                .filter(log -> log.getBusinessType() != null)
                .collect(java.util.stream.Collectors.groupingBy(
                        OperLog::getBusinessType,
                        java.util.stream.Collectors.counting()
                ));

        map.put("todayCount", todayCount);
        map.put("successCount", successCount);
        map.put("failCount", failCount);
        map.put("total", allRecords.size());
        map.put("typeStats", typeMap);
        return Result.success(map);
    }
}