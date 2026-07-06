package com.search.api.search.dto;

import com.search.api.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SearchTaskQueryRequest extends PageRequest {

    private String name;

    private Long sourceId;

    private Integer status;

    public int getLimit() {
        return getPageSize();
    }
}