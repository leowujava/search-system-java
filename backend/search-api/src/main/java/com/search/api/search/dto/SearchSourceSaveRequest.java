package com.search.api.search.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SearchSourceSaveRequest {

    private Long id;

    @NotBlank(message = "数据源名称不能为空")
    private String name;

    @NotBlank(message = "数据源类型不能为空")
    private String sourceType;

    private String host;

    private Integer port;

    private String databaseName;

    private String username;

    private String password;

    private String configJson;

    private String remark;

    private Integer status;
}