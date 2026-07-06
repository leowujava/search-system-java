package com.search.api.system.dto;

import com.search.api.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserQueryRequest extends PageRequest {

    private String username;

    private String phone;

    private Integer status;

    private Long deptId;

    public int getLimit() {
        return getPageSize();
    }
}