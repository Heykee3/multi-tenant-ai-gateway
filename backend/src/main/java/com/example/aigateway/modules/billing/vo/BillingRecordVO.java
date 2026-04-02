package com.example.aigateway.modules.billing.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class BillingRecordVO {

    private Long id;
    private String billNo;
    private Integer bizType;
    private BigDecimal changeAmount;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private Integer status;
    private String createdAt;
}
