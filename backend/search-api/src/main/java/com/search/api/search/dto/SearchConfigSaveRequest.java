package com.search.api.search.dto;

import lombok.Data;

import java.util.List;

@Data
public class SearchConfigSaveRequest {

    private Long id;

    private Long sourceId;

    private String name;

    private String queryType;

    private List<String> queryFields;

    private List<String> returnFields;

    private String filterParams;

    private String sortConfig;

    private Integer pageSize;

    private Integer enableHighlight;

    private List<String> highlightFields;

    private String rerankConfig;

    private Integer status;

    private String remark;
}