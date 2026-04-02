package com.example.aigateway.common.enums;

import lombok.Getter;

@Getter
public enum ErrorCodeEnum {

    SUCCESS(0, "ok"),
    PARAM_INVALID(40001, "参数校验失败"),
    UNAUTHORIZED(40100, "未登录或 token 失效"),
    API_KEY_INVALID(40110, "API Key 无效"),
    FORBIDDEN(40300, "无权限访问"),
    TENANT_DISABLED(40310, "租户已禁用"),
    APP_DISABLED(40320, "应用已禁用"),
    API_KEY_DISABLED(40330, "API Key 已禁用"),
    TOO_MANY_REQUESTS(42900, "请求过于频繁"),
    DAILY_QUOTA_EXCEEDED(42910, "超出日额度"),
    INSUFFICIENT_BALANCE(40200, "余额不足"),
    SYSTEM_ERROR(50000, "系统异常"),
    PROVIDER_CALL_FAILED(50010, "模型渠道调用失败"),
    ASYNC_TASK_FAILED(50020, "异步任务执行失败");

    private final int code;
    private final String message;

    ErrorCodeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
