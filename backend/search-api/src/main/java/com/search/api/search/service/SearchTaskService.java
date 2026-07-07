package com.search.api.search.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.search.dto.SearchTaskQueryRequest;
import com.search.api.search.dto.SearchTaskSaveRequest;
import com.search.search.entity.SearchTask;

public interface SearchTaskService {

    Page<SearchTask> list(SearchTaskQueryRequest request);

    SearchTask getById(Long id);

    void add(SearchTaskSaveRequest request);

    void edit(SearchTaskSaveRequest request);

    void delete(Long id);

    void start(Long id);

    void stop(Long id);
}