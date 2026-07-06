package com.search.search.dto;

import lombok.Data;

@Data
public class SearchRequest {
    private String keyword;
    private Long sourceId;
    private String queryType;
    private String filterParams;
    private String sortField;
    private String sortOrder;
    private Integer pageNum;
    private Integer pageSize;
}