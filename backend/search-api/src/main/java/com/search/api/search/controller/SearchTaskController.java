package com.search.api.search.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.search.dto.SearchTaskQueryRequest;
import com.search.api.search.dto.SearchTaskSaveRequest;
import com.search.common.annotation.Log;
import com.search.common.core.Result;
import com.search.search.entity.SearchTask;
import com.search.api.search.service.SearchTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "搜索任务管理")
@RestController
@RequestMapping("/api/search/task")
@RequiredArgsConstructor
public class SearchTaskController {

    private final SearchTaskService searchTaskService;

    @GetMapping("/list")
    @Operation(summary = "任务列表（分页）")
    public Result<Page<SearchTask>> list(SearchTaskQueryRequest request) {
        return Result.success(searchTaskService.list(request));
    }

    @GetMapping("/info")
    @Operation(summary = "获取任务信息")
    public Result<SearchTask> info(@RequestParam("id") Long id) {
        return Result.success(searchTaskService.getById(id));
    }

    @PostMapping("/add")
    @Operation(summary = "新增任务")
    @Log(title = "搜索任务", businessType = 1)
    public Result<Void> add(@RequestBody SearchTaskSaveRequest request) {
        searchTaskService.add(request);
        return Result.success();
    }

    @PutMapping("/edit")
    @Operation(summary = "修改任务")
    @Log(title = "搜索任务", businessType = 2)
    public Result<Void> edit(@RequestBody SearchTaskSaveRequest request) {
        searchTaskService.edit(request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除任务")
    @Log(title = "搜索任务", businessType = 3)
    public Result<Void> delete(@PathVariable("id") Long id) {
        searchTaskService.delete(id);
        return Result.success();
    }
}