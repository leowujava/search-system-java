package com.search.api.search.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.search.api.search.dto.SearchSourceQueryRequest;
import com.search.api.search.dto.SearchSourceSaveRequest;
import com.search.api.search.service.SearchSourceService;
import com.search.common.core.BizException;
import com.search.common.enums.ErrorCode;
import com.search.common.search.service.SourceTestService;
import com.search.search.entity.SearchSource;
import com.search.search.mapper.SearchSourceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SearchSourceServiceImpl implements SearchSourceService {

    private final SearchSourceMapper sourceMapper;
    private final SourceTestService sourceTestService;

    @Override
    public Page<SearchSource> list(SearchSourceQueryRequest request) {
        Page<SearchSource> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<SearchSource> queryWrapper = new LambdaQueryWrapper<SearchSource>()
                .like(StringUtils.hasText(request.getName()), SearchSource::getName, request.getName())
                .eq(StringUtils.hasText(request.getSourceType()), SearchSource::getSourceType, request.getSourceType())
                .eq(request.getStatus() != null, SearchSource::getStatus, request.getStatus())
                .orderByDesc(SearchSource::getCreateTime);
        return sourceMapper.selectPage(page, queryWrapper);
    }

    @Override
    public SearchSource getById(Long id) {
        return sourceMapper.selectById(id);
    }

    @Override
    public void add(SearchSourceSaveRequest request) {
        Long exists = sourceMapper.selectCount(
                new LambdaQueryWrapper<SearchSource>()
                        .eq(SearchSource::getName, request.getName())
        );
        if (exists > 0) {
            throw new BizException(ErrorCode.DATA_INTEGRITY_ERROR);
        }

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

        sourceMapper.insert(source);
    }

    @Override
    public void edit(SearchSourceSaveRequest request) {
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
    }

    @Override
    public void delete(Long id) {
        sourceMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> testConnection(Long id) {
        SearchSource source = sourceMapper.selectById(id);
        if (source == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("testStatus", 2);
            result.put("testResult", "数据源不存在");
            return result;
        }

        Map<String, Object> result = new HashMap<>();
        try {
            String testResult = sourceTestService.testSourceConnection(source);
            source.setTestStatus(1);
            source.setTestResult(testResult);
            sourceMapper.updateById(source);
            result.put("testStatus", 1);
            result.put("testResult", testResult);
        } catch (Exception e) {
            source.setTestStatus(2);
            source.setTestResult("连接失败: " + e.getMessage());
            sourceMapper.updateById(source);
            result.put("testStatus", 2);
            result.put("testResult", "连接失败: " + e.getMessage());
        }
        return result;
    }
}