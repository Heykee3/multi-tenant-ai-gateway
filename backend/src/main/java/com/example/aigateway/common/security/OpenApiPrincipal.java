package com.example.aigateway.common.security;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OpenApiPrincipal {

    private Long apiKeyId;
    private Long tenantId;
    private Long appId;
    private String keyPrefix;
    private String appName;
    private String tenantCode;
}
