package com.example.aigateway.modules.usage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("usage_summary_day")
public class UsageSummaryDay {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private Long appId;
    private Long providerId;
    private String modelCode;
    private LocalDate statDate;
    private Long requestCount;
    private Long successCount;
    private Long failedCount;
    private Long inputTokens;
    private Long outputTokens;
    private Long totalTokens;
    private BigDecimal totalAmount;
    private Integer avgLatencyMs;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
