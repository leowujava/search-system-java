package com.search.search.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.search.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("search_config")
public class SearchConfig extends BaseEntity {

    private Long sourceId;

    private String name;

    private String queryType;

    private String queryFields;

    private String returnFields;

    private String filterParams;

    private String sortConfig;

    private Integer pageSize;

    private Integer enableHighlight;

    private String highlightFields;

    private String rerankConfig;

    private Integer status;
}