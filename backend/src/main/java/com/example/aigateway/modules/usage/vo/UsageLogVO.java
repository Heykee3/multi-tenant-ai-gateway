package com.example.aigateway.modules.usage.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class UsageLogVO {

    private Long id;
    private String requestId;
    private String appName;
    private String modelCode;
    private Integer requestStatus;
    private Long inputTokens;
    private Long outputTokens;
    private Long totalTokens;
    private Integer latencyMs;
    private BigDecimal totalAmount;
    private String occurredAt;
}
