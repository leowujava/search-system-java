package com.search.common.enums;

import lombok.Getter;

@Getter
public enum ErrorCode {
    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    AUTH_ERROR(401, "未认证"),
    ACCESS_DENIED(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    USER_NOT_FOUND(404, "用户不存在"),
    USER_DISABLED(403, "用户已被禁用"),
    PASSWORD_ERROR(401, "密码错误"),
    TOKEN_EXPIRED(401, "Token已过期"),
    TOKEN_INVALID(401, "Token无效"),
    BUS_ERROR(500, "操作失败"),
    FILE_UPLOAD_ERROR(500, "文件上传失败"),
    DATA_INTEGRITY_ERROR(500, "数据已存在"),
    SYSTEM_ERROR(500, "系统异常");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}