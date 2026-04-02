package com.example.aigateway.modules.usage.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class DashboardSummaryVO {

    private Long todayRequestCount;
    private BigDecimal todaySuccessRate;
    private BigDecimal monthAmount;
    private BigDecimal availableBalance;
    private Integer warningStatus;
    private Integer avgLatencyMs;
}
