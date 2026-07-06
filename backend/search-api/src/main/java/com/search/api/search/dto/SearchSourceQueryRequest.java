package com.search.api.search.dto;

import com.search.api.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SearchSourceQueryRequest extends PageRequest {

    private String name;

    private String sourceType;

    private Integer status;

    public int getLimit() {
        return getPageSize();
    }
}