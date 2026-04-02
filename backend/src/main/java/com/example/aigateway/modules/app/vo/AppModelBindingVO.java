package com.example.aigateway.modules.app.vo;

import lombok.Data;

@Data
public class AppModelBindingVO {

    private Long providerId;
    private String providerName;
    private String modelCode;
    private Integer priority;
    private Boolean enabled;
}
