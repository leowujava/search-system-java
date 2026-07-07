package com.search.api.log.dto;

import com.search.api.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class OperLogQueryRequest extends PageRequest {

    private String title;

    private String operName;

    private String status;

    private String businessType;

    public int getLimit() {
        return getPageSize();
    }
}