package com.search.api.search.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.search.dto.SearchTaskQueryRequest;
import com.search.api.search.dto.SearchTaskSaveRequest;
import com.search.api.search.service.SearchTaskService;
import com.search.search.entity.SearchTask;
import com.search.search.mapper.SearchTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class SearchTaskServiceImpl implements SearchTaskService {

    private final SearchTaskMapper taskMapper;

    @Override
    public Page<SearchTask> list(SearchTaskQueryRequest request) {
        Page<SearchTask> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<SearchTask> queryWrapper = new LambdaQueryWrapper<SearchTask>()
                .like(StringUtils.hasText(request.getName()), SearchTask::getName, request.getName())
                .eq(request.getSourceId() != null, SearchTask::getSourceId, request.getSourceId())
                .eq(request.getStatus() != null, SearchTask::getStatus, request.getStatus())
                .orderByDesc(SearchTask::getCreateTime);
        return taskMapper.selectPage(page, queryWrapper);
    }

    @Override
    public SearchTask getById(Long id) {
        return taskMapper.selectById(id);
    }

    @Override
    public void add(SearchTaskSaveRequest request) {
        SearchTask task = new SearchTask();
        task.setName(request.getName());
        task.setSourceId(request.getSourceId());
        task.setConfigId(request.getConfigId());
        task.setTaskType(request.getTaskType());
        task.setSchedule(request.getSchedule());
        task.setStatus(request.getStatus());
        task.setRemark(request.getRemark());
        taskMapper.insert(task);
    }

    @Override
    public void edit(SearchTaskSaveRequest request) {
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
    }

    @Override
    public void delete(Long id) {
        taskMapper.deleteById(id);
    }

    @Override
    public void start(Long id) {
        SearchTask task = new SearchTask();
        task.setId(id);
        task.setStatus(1);
        taskMapper.updateById(task);
    }

    @Override
    public void stop(Long id) {
        SearchTask task = new SearchTask();
        task.setId(id);
        task.setStatus(0);
        taskMapper.updateById(task);
    }
}