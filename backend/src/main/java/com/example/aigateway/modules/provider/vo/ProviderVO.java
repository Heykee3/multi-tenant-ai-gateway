package com.example.aigateway.modules.provider.vo;

import lombok.Data;

@Data
public class ProviderVO {

    private Long id;
    private String providerCode;
    private String providerName;
    private Integer providerType;
    private String baseUrl;
    private Boolean enabled;
    private Integer healthStatus;
    private Integer timeoutMs;
    private String remark;
    private String createdAt;
}
