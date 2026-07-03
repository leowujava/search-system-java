package com.search.api.log.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.search.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_oper_log")
public class OperLog extends BaseEntity {

    private String title;

    private String businessType;

    private String method;

    private String requestMethod;

    private String operatorType;

    private String operName;

    private String deptName;

    private String operUrl;

    private String operIp;

    private String operParam;

    private String jsonResult;

    private String status;

    private String errorMsg;

    private String operTime;

    private Long costTime;
}