package com.example.aigateway.modules.pricing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("model_pricing")
public class ModelPricing {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long providerId;
    private String modelCode;
    private Integer billingType;
    private String currency;
    @TableField("input_price_per_1k")
    private BigDecimal inputPricePer1k;
    @TableField("output_price_per_1k")
    private BigDecimal outputPricePer1k;
    private BigDecimal requestPrice;
    private BigDecimal filePrice;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    private Integer enabled;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
