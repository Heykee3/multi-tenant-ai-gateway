package com.example.aigateway.modules.billing.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class BalanceVO {

    private BigDecimal availableAmount;
    private BigDecimal frozenAmount;
    private BigDecimal warningThreshold;
    private Integer status;
}
