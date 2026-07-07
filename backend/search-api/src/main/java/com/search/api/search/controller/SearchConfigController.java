package com.search.api.search.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.search.api.search.dto.SearchConfigQueryRequest;
import com.search.api.search.dto.SearchConfigSaveRequest;
import com.search.common.annotation.Log;
import com.search.common.core.Result;
import com.search.search.entity.SearchConfig;
import com.search.search.mapper.SearchConfigMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "搜索配置管理")
@RestController
@RequestMapping("/api/search/config")
@RequiredArgsConstructor
public class SearchConfigController {

    private final SearchConfigMapper configMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/list")
    @Operation(summary = "搜索配置列表（分页）")
    public Result<Page<SearchConfig>> list(SearchConfigQueryRequest request) {
        Page<SearchConfig> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<SearchConfig> queryWrapper = new LambdaQueryWrapper<SearchConfig>()
                .like(StringUtils.hasText(request.getName()), SearchConfig::getName, request.getName())
                .eq(request.getSourceId() != null, SearchConfig::getSourceId, request.getSourceId())
                .eq(request.getStatus() != null, SearchConfig::getStatus, request.getStatus())
                .orderByDesc(SearchConfig::getCreateTime);
        return Result.success(configMapper.selectPage(page, queryWrapper));
    }

    @GetMapping("/info")
    @Operation(summary = "获取配置信息")
    public Result<SearchConfig> info(@RequestParam("id") Long id) {
        return Result.success(configMapper.selectById(id));
    }

    @PostMapping("/add")
    @Operation(summary = "新增搜索配置")
    @Log(title = "搜索配置", businessType = 1)
    public Result<Void> add(@RequestBody SearchConfigSaveRequest request) {
        SearchConfig config = toEntity(request);
        configMapper.insert(config);
        return Result.success();
    }

    @PutMapping("/edit")
    @Operation(summary = "修改搜索配置")
    @Log(title = "搜索配置", businessType = 2)
    public Result<Void> edit(@RequestBody SearchConfigSaveRequest request) {
        SearchConfig config = toEntity(request);
        configMapper.updateById(config);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除搜索配置")
    @Log(title = "搜索配置", businessType = 3)
    public Result<Void> delete(@PathVariable("id") Long id) {
        configMapper.deleteById(id);
        return Result.success();
    }

    @PostMapping("/listBySource")
    @Operation(summary = "根据数据源获取配置列表")
    public Result<List<SearchConfig>> listBySource(@RequestParam("sourceId") Long sourceId) {
        List<SearchConfig> list = configMapper.selectList(
                new LambdaQueryWrapper<SearchConfig>()
                        .eq(SearchConfig::getSourceId, sourceId)
                        .orderByAsc(SearchConfig::getCreateTime)
        );
        return Result.success(list);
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