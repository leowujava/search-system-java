package com.search.api.search.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.search.dto.SearchConfigQueryRequest;
import com.search.api.search.dto.SearchConfigSaveRequest;
import com.search.search.entity.SearchConfig;

import java.util.List;

public interface SearchConfigService {

    Page<SearchConfig> list(SearchConfigQueryRequest request);

    SearchConfig getById(Long id);

    void add(SearchConfigSaveRequest request);

    void edit(SearchConfigSaveRequest request);

    void delete(Long id);

    List<SearchConfig> listBySource(Long sourceId);
}