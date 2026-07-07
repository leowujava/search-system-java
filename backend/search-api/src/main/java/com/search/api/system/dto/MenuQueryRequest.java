package com.search.api.system.dto;

import com.search.api.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class MenuQueryRequest extends PageRequest {
    private String name;
    private Long parentId;
    private Integer status;
}