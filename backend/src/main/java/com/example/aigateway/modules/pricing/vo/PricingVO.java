package com.example.aigateway.modules.pricing.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PricingVO {

    private Long id;
    private Long providerId;
    private String providerName;
    private String modelCode;
    private Integer billingType;
    private String currency;
    private BigDecimal inputPricePer1k;
    private BigDecimal outputPricePer1k;
    private BigDecimal requestPrice;
    private BigDecimal filePrice;
    private String effectiveFrom;
    private String effectiveTo;
    private Boolean enabled;
}
