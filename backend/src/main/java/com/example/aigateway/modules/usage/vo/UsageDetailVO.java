package com.example.aigateway.modules.usage.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class UsageDetailVO {

    private Long id;
    private String requestId;
    private String traceId;
    private String appName;
    private String providerName;
    private String modelCode;
    private Integer requestStatus;
    private String errorCode;
    private String errorMessage;
    private Long inputTokens;
    private Long outputTokens;
    private Long totalTokens;
    private Integer latencyMs;
    private BigDecimal totalAmount;
    private String occurredAt;
}
