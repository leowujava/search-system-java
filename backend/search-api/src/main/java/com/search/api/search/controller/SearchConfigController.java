package com.search.api.search.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.search.dto.SearchConfigQueryRequest;
import com.search.api.search.dto.SearchConfigSaveRequest;
import com.search.common.annotation.Log;
import com.search.common.core.Result;
import com.search.search.entity.SearchConfig;
import com.search.api.search.service.SearchConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "搜索配置管理")
@RestController
@RequestMapping("/api/search/config")
@RequiredArgsConstructor
public class SearchConfigController {

    private final SearchConfigService searchConfigService;

    @GetMapping("/list")
    @Operation(summary = "搜索配置列表（分页）")
    public Result<Page<SearchConfig>> list(SearchConfigQueryRequest request) {
        return Result.success(searchConfigService.list(request));
    }

    @GetMapping("/info")
    @Operation(summary = "获取配置信息")
    public Result<SearchConfig> info(@RequestParam("id") Long id) {
        return Result.success(searchConfigService.getById(id));
    }

    @PostMapping("/add")
    @Operation(summary = "新增搜索配置")
    @Log(title = "搜索配置", businessType = 1)
    public Result<Void> add(@RequestBody SearchConfigSaveRequest request) {
        searchConfigService.add(request);
        return Result.success();
    }

    @PutMapping("/edit")
    @Operation(summary = "修改搜索配置")
    @Log(title = "搜索配置", businessType = 2)
    public Result<Void> edit(@RequestBody SearchConfigSaveRequest request) {
        searchConfigService.edit(request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除搜索配置")
    @Log(title = "搜索配置", businessType = 3)
    public Result<Void> delete(@PathVariable("id") Long id) {
        searchConfigService.delete(id);
        return Result.success();
    }

    @PostMapping("/listBySource")
    @Operation(summary = "根据数据源获取配置列表")
    public Result<List<SearchConfig>> listBySource(@RequestParam("sourceId") Long sourceId) {
        return Result.success(searchConfigService.listBySource(sourceId));
    }
}