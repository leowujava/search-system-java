package com.search.api.search.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.search.api.search.dto.SearchConfigQueryRequest;
import com.search.api.search.dto.SearchConfigSaveRequest;
import com.search.api.search.service.SearchConfigService;
import com.search.search.entity.SearchConfig;
import com.search.search.mapper.SearchConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchConfigServiceImpl implements SearchConfigService {

    private final SearchConfigMapper configMapper;
    private final ObjectMapper objectMapper;

    @Override
    public Page<SearchConfig> list(SearchConfigQueryRequest request) {
        Page<SearchConfig> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<SearchConfig> queryWrapper = new LambdaQueryWrapper<SearchConfig>()
                .like(StringUtils.hasText(request.getName()), SearchConfig::getName, request.getName())
                .eq(request.getSourceId() != null, SearchConfig::getSourceId, request.getSourceId())
                .eq(request.getStatus() != null, SearchConfig::getStatus, request.getStatus())
                .orderByDesc(SearchConfig::getCreateTime);
        return configMapper.selectPage(page, queryWrapper);
    }

    @Override
    public SearchConfig getById(Long id) {
        return configMapper.selectById(id);
    }

    @Override
    public void add(SearchConfigSaveRequest request) {
        SearchConfig config = toEntity(request);
        configMapper.insert(config);
    }

    @Override
    public void edit(SearchConfigSaveRequest request) {
        SearchConfig config = toEntity(request);
        configMapper.updateById(config);
    }

    @Override
    public void delete(Long id) {
        configMapper.deleteById(id);
    }

    @Override
    public List<SearchConfig> listBySource(Long sourceId) {
        return configMapper.selectList(
                new LambdaQueryWrapper<SearchConfig>()
                        .eq(SearchConfig::getSourceId, sourceId)
                        .orderByAsc(SearchConfig::getCreateTime)
        );
    }

    private SearchConfig toEntity(SearchConfigSaveRequest request) {
        SearchConfig config = new SearchConfig();
        config.setId(request.getId());
        config.setSourceId(request.getSourceId());
        config.setName(request.getName());
        config.setQueryType(request.getQueryType());
        config.setQueryFields(listToJson(request.getQueryFields()));
        config.setReturnFields(listToJson(request.getReturnFields()));
        config.setFilterParams(request.getFilterParams());
        config.setSortConfig(request.getSortConfig());
        config.setPageSize(request.getPageSize());
        config.setEnableHighlight(request.getEnableHighlight());
        config.setHighlightFields(listToJson(request.getHighlightFields()));
        config.setRerankConfig(request.getRerankConfig());
        config.setStatus(request.getStatus());
        config.setRemark(request.getRemark());
        return config;
    }

    private String listToJson(List<String> list) {
        if (list == null || list.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return null;
        }
    }
}