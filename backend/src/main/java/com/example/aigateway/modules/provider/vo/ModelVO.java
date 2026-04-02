package com.example.aigateway.modules.provider.vo;

import lombok.Data;

@Data
public class ModelVO {

    private Long id;
    private Long providerId;
    private String providerName;
    private String modelCode;
    private String modelName;
    private Integer modelType;
    private Integer contextWindow;
    private Integer maxOutputTokens;
    private Boolean enabled;
}
