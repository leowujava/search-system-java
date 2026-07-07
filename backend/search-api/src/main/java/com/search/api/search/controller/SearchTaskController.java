package com.search.api.search.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.search.dto.SearchTaskQueryRequest;
import com.search.api.search.dto.SearchTaskSaveRequest;
import com.search.common.annotation.Log;
import com.search.common.core.Result;
import com.search.search.entity.SearchTask;
import com.search.search.mapper.SearchTaskMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Tag(name = "搜索任务管理")
@RestController
@RequestMapping("/api/search/task")
@RequiredArgsConstructor
public class SearchTaskController {

    private final SearchTaskMapper taskMapper;

    @GetMapping("/list")
    @Operation(summary = "任务列表（分页）")
    public Result<Page<SearchTask>> list(SearchTaskQueryRequest request) {
        Page<SearchTask> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<SearchTask> queryWrapper = new LambdaQueryWrapper<SearchTask>()
                .like(StringUtils.hasText(request.getName()), SearchTask::getName, request.getName())
                .eq(request.getSourceId() != null, SearchTask::getSourceId, request.getSourceId())
                .eq(request.getStatus() != null, SearchTask::getStatus, request.getStatus())
                .orderByDesc(SearchTask::getCreateTime);
        return Result.success(taskMapper.selectPage(page, queryWrapper));
    }

    @GetMapping("/info")
    @Operation(summary = "获取任务信息")
    public Result<SearchTask> info(@RequestParam("id") Long id) {
        return Result.success(taskMapper.selectById(id));
    }

    @PostMapping("/add")
    @Operation(summary = "新增任务")
    @Log(title = "搜索任务", businessType = 1)
    public Result<Void> add(@RequestBody SearchTaskSaveRequest request) {
        SearchTask task = new SearchTask();
        task.setName(request.getName());
        task.setSourceId(request.getSourceId());
        task.setConfigId(request.getConfigId());
        task.setTaskType(request.getTaskType());
        task.setSchedule(request.getSchedule());
        task.setStatus(request.getStatus());
        task.setRemark(request.getRemark());
        taskMapper.insert(task);
        return Result.success();
    }

    @PutMapping("/edit")
    @Operation(summary = "修改任务")
    @Log(title = "搜索任务", businessType = 2)
    public Result<Void> edit(@RequestBody SearchTaskSaveRequest request) {
        SearchTask task = new SearchTask();
        task.setId(request.getId());
        task.setName(request.getName());
        task.setSourceId(request.getSourceId());
        task.setConfigId(request.getConfigId());
        task.setTaskType(request.getTaskType());
        task.setSchedule(request.getSchedule());
        task.setStatus(request.getStatus());
        task.setRemark(request.getRemark());
        taskMapper.updateById(task);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除任务")
    @Log(title = "搜索任务", businessType = 3)
    public Result<Void> delete(@PathVariable("id") Long id) {
        taskMapper.deleteById(id);
        return Result.success();
    }

    @PostMapping("/start")
    @Operation(summary = "启动任务")
    public Result<Void> start(@RequestParam("id") Long id) {
        SearchTask task = new SearchTask();
        task.setId(id);
        task.setStatus(1);
        taskMapper.updateById(task);
        return Result.success();
    }

    @PostMapping("/stop")
    @Operation(summary = "停止任务")
    public Result<Void> stop(@RequestParam("id") Long id) {
        SearchTask task = new SearchTask();
        task.setId(id);
        task.setStatus(0);
        taskMapper.updateById(task);
        return Result.success();
    }
}