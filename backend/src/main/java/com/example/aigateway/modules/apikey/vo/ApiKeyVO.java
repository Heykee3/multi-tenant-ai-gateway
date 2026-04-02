package com.example.aigateway.modules.apikey.vo;

import lombok.Data;

@Data
public class ApiKeyVO {

    private Long id;
    private Long appId;
    private String appName;
    private String keyName;
    private String keyPrefix;
    private Integer status;
    private Integer rateLimitQps;
    private Long dailyQuota;
    private String expiredAt;
    private String lastUsedAt;
    private String createdAt;
}
