package com.search.api.log.dto;

import com.search.api.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class OperLogQueryRequest extends PageRequest {

    private String title;

    private String operName;

    private String deptName;

    private String status;

    private String businessType;

    private String operUrl;

    private String method;

    private LocalDate startTime;

    private LocalDate endTime;

    public int getLimit() {
        return getPageSize();
    }
}