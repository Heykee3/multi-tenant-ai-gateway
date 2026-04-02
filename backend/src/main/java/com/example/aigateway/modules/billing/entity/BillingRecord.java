package com.example.aigateway.modules.billing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("billing_record")
public class BillingRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String billNo;
    private Integer bizType;
    private String bizId;
    private BigDecimal changeAmount;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private String currency;
    private Integer status;
    private String remark;
    private LocalDateTime createdAt;
}
