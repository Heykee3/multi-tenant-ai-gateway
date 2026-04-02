package com.example.aigateway.modules.billing.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class MonthlyBillVO {

    private Long id;
    private String billMonth;
    private Long requestCount;
    private Long totalTokens;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payableAmount;
    private BigDecimal paidAmount;
    private Integer status;
    private String generatedAt;
}
