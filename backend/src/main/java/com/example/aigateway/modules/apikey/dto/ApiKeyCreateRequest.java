package com.example.aigateway.modules.apikey.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApiKeyCreateRequest {

    @NotNull(message = "appId不能为空")
    private Long appId;

    @NotBlank(message = "keyName不能为空")
    private String keyName;

    @NotNull(message = "rateLimitQps不能为空")
    private Integer rateLimitQps;

    @NotNull(message = "dailyQuota不能为空")
    private Long dailyQuota;

    private String expiredAt;
}
