package com.search.api.search.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.search.dto.SearchSourceQueryRequest;
import com.search.api.search.dto.SearchSourceSaveRequest;
import com.search.search.entity.SearchSource;

import java.util.Map;

public interface SearchSourceService {

    Page<SearchSource> list(SearchSourceQueryRequest request);

    SearchSource getById(Long id);

    void add(SearchSourceSaveRequest request);

    void edit(SearchSourceSaveRequest request);

    void delete(Long id);

    Map<String, Object> testConnection(Long id);
}