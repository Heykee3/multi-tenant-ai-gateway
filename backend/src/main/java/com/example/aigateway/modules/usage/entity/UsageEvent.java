package com.example.aigateway.modules.usage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("usage_event")
public class UsageEvent {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private Long appId;
    private Long apiKeyId;
    private Long providerId;
    private String modelCode;
    private String requestId;
    private String traceId;
    private String clientIp;
    private String endpoint;
    private Integer requestStatus;
    private String errorCode;
    private String errorMessage;
    private Long inputTokens;
    private Long outputTokens;
    private Long totalTokens;
    private Integer latencyMs;
    private BigDecimal unitPriceInput;
    private BigDecimal unitPriceOutput;
    private BigDecimal requestPrice;
    private BigDecimal totalAmount;
    private Integer billingStatus;
    private LocalDateTime occurredAt;
    private LocalDateTime createdAt;
}
