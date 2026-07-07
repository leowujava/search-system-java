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
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import java.util.Objects;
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
                .like(StringUtils.hasText(request.getDeptName()), OperLog::getDeptName, request.getDeptName())
                .eq(StringUtils.hasText(request.getStatus()), OperLog::getStatus, request.getStatus())
                .eq(StringUtils.hasText(request.getBusinessType()), OperLog::getBusinessType, request.getBusinessType())
                .eq(StringUtils.hasText(request.getOperUrl()), OperLog::getOperUrl, request.getOperUrl())
                .like(StringUtils.hasText(request.getMethod()), OperLog::getMethod, request.getMethod());

        if (Objects.nonNull(request.getStartTime())) {
            queryWrapper.ge(OperLog::getCreateTime, LocalDateTime.of(request.getStartTime(), LocalTime.MIN));
        }
        if (Objects.nonNull(request.getEndTime())) {
            queryWrapper.le(OperLog::getCreateTime, LocalDateTime.of(request.getEndTime(), LocalTime.MAX));
        }

        queryWrapper.orderByDesc(OperLog::getCreateTime);
        return Result.success(operLogMapper.selectPage(page, queryWrapper));
    }

    @PostMapping("/export")
    @Operation(summary = "导出操作日志")
    public Result<List<OperLog>> export(OperLogQueryRequest request) {
        var queryWrapper = new LambdaQueryWrapper<OperLog>()
                .like(StringUtils.hasText(request.getTitle()), OperLog::getTitle, request.getTitle())
                .like(StringUtils.hasText(request.getOperName()), OperLog::getOperName, request.getOperName())
                .like(StringUtils.hasText(request.getDeptName()), OperLog::getDeptName, request.getDeptName())
                .eq(StringUtils.hasText(request.getStatus()), OperLog::getStatus, request.getStatus())
                .eq(StringUtils.hasText(request.getBusinessType()), OperLog::getBusinessType, request.getBusinessType())
                .eq(StringUtils.hasText(request.getOperUrl()), OperLog::getOperUrl, request.getOperUrl())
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
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = LocalDateTime.of(today, LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(today, LocalTime.MAX);

        long todayCount = operLogMapper.selectCount(
                new LambdaQueryWrapper<OperLog>()
                        .ge(OperLog::getCreateTime, startOfDay)
                        .le(OperLog::getCreateTime, endOfDay));

        long successCount = operLogMapper.selectCount(
                new LambdaQueryWrapper<OperLog>()
                        .eq(OperLog::getStatus, "0"));

        long failCount = operLogMapper.selectCount(
                new LambdaQueryWrapper<OperLog>()
                        .eq(OperLog::getStatus, "1"));

        long totalCount = operLogMapper.selectCount(null);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("todayCount", todayCount);
        map.put("successCount", successCount);
        map.put("failCount", failCount);
        map.put("total", totalCount);
        map.put("successRate", totalCount > 0 ? String.format("%.2f%%", (double)successCount/totalCount*100) : "0.00%");

        return Result.success(map);
    }
}