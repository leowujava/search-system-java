package com.search.api.search.dto;

import lombok.Data;

@Data
public class SearchTaskSaveRequest {

    private Long id;

    private String name;

    private Long sourceId;

    private Long configId;

    private String taskType;

    private String schedule;

    private Integer status;

    private String remark;
}