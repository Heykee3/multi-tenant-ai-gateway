package com.example.aigateway.modules.billing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("monthly_bill")
public class MonthlyBill {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String billMonth;
    private Long requestCount;
    private Long inputTokens;
    private Long outputTokens;
    private Long totalTokens;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payableAmount;
    private BigDecimal paidAmount;
    private Integer status;
    private LocalDateTime generatedAt;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
