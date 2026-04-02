package com.example.aigateway.modules.billing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("account_balance")
public class AccountBalance {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String currency;
    private BigDecimal availableAmount;
    private BigDecimal frozenAmount;
    private BigDecimal totalRecharged;
    private BigDecimal totalConsumed;
    private BigDecimal warningThreshold;
    private Integer status;
    private Integer version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
