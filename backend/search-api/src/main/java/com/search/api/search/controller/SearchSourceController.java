package com.search.api.search.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.search.dto.SearchSourceQueryRequest;
import com.search.api.search.dto.SearchSourceSaveRequest;
import com.search.common.annotation.Log;
import com.search.common.core.Result;
import com.search.search.entity.SearchSource;
import com.search.api.search.service.SearchSourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "数据源管理")
@RestController
@RequestMapping("/api/search/source")
@RequiredArgsConstructor
public class SearchSourceController {

    private final SearchSourceService searchSourceService;

    @GetMapping("/list")
    @Operation(summary = "数据源列表（分页）")
    public Result<Page<SearchSource>> list(SearchSourceQueryRequest request) {
        return Result.success(searchSourceService.list(request));
    }

    @GetMapping("/info")
    @Operation(summary = "获取数据源信息")
    public Result<SearchSource> info(@RequestParam("id") Long id) {
        return Result.success(searchSourceService.getById(id));
    }

    @PostMapping("/add")
    @Operation(summary = "新增数据源")
    @Log(title = "数据源", businessType = 1)
    public Result<Void> add(@RequestBody SearchSourceSaveRequest request) {
        searchSourceService.add(request);
        return Result.success();
    }

    @PutMapping("/edit")
    @Operation(summary = "修改数据源")
    @Log(title = "数据源", businessType = 2)
    public Result<Void> edit(@RequestBody SearchSourceSaveRequest request) {
        searchSourceService.edit(request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除数据源")
    @Log(title = "数据源", businessType = 3)
    public Result<Void> delete(@PathVariable("id") Long id) {
        searchSourceService.delete(id);
        return Result.success();
    }

    @PostMapping("/testConnection")
    @Operation(summary = "测试连接")
    public Result<java.util.Map<String, Object>> testConnection(@RequestParam("id") Long id) {
        return Result.success(searchSourceService.testConnection(id));
    }
}