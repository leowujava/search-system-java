package com.search.search.controller;

import com.search.common.core.Result;
import com.search.search.dto.SearchRequest;
import com.search.search.dto.SearchResponse;
import com.search.search.service.SearchService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search/v1")
public class SearchController {

    @Resource
    private SearchService searchService;

    @PostMapping("/query")
    public Result<SearchResponse> query(@RequestBody SearchRequest request) {
        return Result.success(searchService.query(request));
    }
}