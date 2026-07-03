package com.search.api.log.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.search.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_login_log")
public class LoginLog extends BaseEntity {

    private String loginName;

    private String status;

    private String msg;

    private String ipaddr;

    private String loginLocation;

    private String browser;

    private String os;
}