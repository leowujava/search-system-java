package com.search.api.log.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_login_log")
public class LoginLog {

    @TableId
    private Long id;

    @TableField("username")
    private String loginName;

    private String status;

    @TableField("status_msg")
    private String msg;

    private String ipaddr;

    @TableField("login_location")
    private String loginLocation;

    private String browser;

    private String os;

    @TableField("login_time")
    private LocalDateTime createTime;
}