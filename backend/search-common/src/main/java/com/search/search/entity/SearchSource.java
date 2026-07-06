package com.search.search.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.search.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("search_source")
public class SearchSource extends BaseEntity {

    private String name;

    private String sourceType;

    private String host;

    private Integer port;

    private String databaseName;

    private String username;

    private String password;

    private String configJson;

    private String testResult;

    private Integer testStatus;

    private Integer status;
}