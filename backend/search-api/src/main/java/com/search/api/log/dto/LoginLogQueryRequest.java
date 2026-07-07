package com.search.api.log.dto;

import com.search.api.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class LoginLogQueryRequest extends PageRequest {

    private String loginName;

    private String status;

    private String ipaddr;

    public int getLimit() {
        return getPageSize();
    }
}