package com.example.aigateway.modules.billing.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class RechargeRecordVO {

    private Long id;
    private String rechargeNo;
    private BigDecimal amount;
    private String currency;
    private String channel;
    private Integer status;
    private String createdAt;
}
