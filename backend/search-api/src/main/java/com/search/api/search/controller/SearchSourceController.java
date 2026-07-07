package com.search.api.search.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.search.dto.SearchSourceQueryRequest;
import com.search.api.search.dto.SearchSourceSaveRequest;
import com.search.common.annotation.Log;
import com.search.common.core.Result;
import com.search.search.entity.SearchSource;
import com.search.search.mapper.SearchSourceMapper;
import com.search.common.search.service.SourceTestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Tag(name = "数据源管理")
@RestController
@RequestMapping("/api/search/source")
@RequiredArgsConstructor
public class SearchSourceController {

    private final SearchSourceMapper sourceMapper;
    private final SourceTestService sourceTestService;

    @GetMapping("/list")
    @Operation(summary = "数据源列表（分页）")
    public Result<Page<SearchSource>> list(SearchSourceQueryRequest request) {
        Page<SearchSource> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<SearchSource> queryWrapper = new LambdaQueryWrapper<SearchSource>()
                .like(StringUtils.hasText(request.getName()), SearchSource::getName, request.getName())
                .eq(StringUtils.hasText(request.getSourceType()), SearchSource::getSourceType, request.getSourceType())
                .eq(request.getStatus() != null, SearchSource::getStatus, request.getStatus())
                .orderByDesc(SearchSource::getCreateTime);
        return Result.success(sourceMapper.selectPage(page, queryWrapper));
    }

    @GetMapping("/info")
    @Operation(summary = "获取数据源信息")
    public Result<SearchSource> info(@RequestParam("id") Long id) {
        return Result.success(sourceMapper.selectById(id));
    }

@PostMapping("/add")
    @Operation(summary = "新增数据源")
    @Log(title = "数据源", businessType = 1)
    public Result<Void> add(@RequestBody SearchSourceSaveRequest request) {
        SearchSource source = new SearchSource();
        source.setName(request.getName());
        source.setSourceType(request.getSourceType());
        source.setHost(request.getHost());
        source.setPort(request.getPort());
        source.setDatabaseName(request.getDatabaseName());
        source.setUsername(request.getUsername());
        source.setPassword(request.getPassword());
        source.setConfigJson(request.getConfigJson());
        source.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        source.setRemark(request.getRemark());
        source.setTestStatus(0);

        Long exists = sourceMapper.selectCount(
                new LambdaQueryWrapper<SearchSource>()
                        .eq(SearchSource::getName, request.getName())
        );
        if (exists > 0) {
            return Result.error("数据源名称已存在");
        }

        sourceMapper.insert(source);
        return Result.success();
    }

@PutMapping("/edit")
    @Operation(summary = "修改数据源")
    @Log(title = "数据源", businessType = 2)
    public Result<Void> edit(@RequestBody SearchSourceSaveRequest request) {
        SearchSource source = new SearchSource();
        source.setId(request.getId());
        source.setName(request.getName());
        source.setHost(request.getHost());
        source.setPort(request.getPort());
        source.setDatabaseName(request.getDatabaseName());
        source.setUsername(request.getUsername());
        if (StringUtils.hasText(request.getPassword())) {
            source.setPassword(request.getPassword());
        }
        source.setConfigJson(request.getConfigJson());
        source.setStatus(request.getStatus());
        source.setRemark(request.getRemark());

        sourceMapper.updateById(source);
        return Result.success();
    }

@DeleteMapping("/{id}")
    @Operation(summary = "删除数据源")
    @Log(title = "数据源", businessType = 3)
    public Result<Void> delete(@PathVariable("id") Long id) {
        sourceMapper.deleteById(id);
        return Result.success();
    }

    @PostMapping("/testConnection")
    @Operation(summary = "测试连接")
    public Result<java.util.Map<String, Object>> testConnection(@RequestParam("id") Long id) {
        SearchSource source = sourceMapper.selectById(id);
        if (source == null) {
            return Result.error("数据源不存在");
        }
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        try {
            String testResult = sourceTestService.testSourceConnection(source);
            source.setTestStatus(1);
            source.setTestResult(testResult);
            sourceMapper.updateById(source);
            result.put("testStatus", 1);
            result.put("testResult", testResult);
            return Result.success(result);
        } catch (Exception e) {
            source.setTestStatus(2);
            source.setTestResult("连接失败: " + e.getMessage());
            sourceMapper.updateById(source);
            result.put("testStatus", 2);
            result.put("testResult", "连接失败: " + e.getMessage());
            return Result.error(500, "连接失败: " + e.getMessage());
        }
    }

    private static String getSourceTypeLabel(String type) {
        if (type == null) {
            return "--";
        }
        var map = new java.util.LinkedHashMap<String, String>();
        map.put("MYSQL", "MySQL");
        map.put("ELASTICSEARCH", "Elasticsearch");
        map.put("HTTP_API", "HTTP API");
        map.put("DATABASE", "数据库");
        return map.getOrDefault(type, type);
    }
}