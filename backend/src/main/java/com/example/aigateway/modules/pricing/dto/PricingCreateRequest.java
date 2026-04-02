package com.example.aigateway.modules.pricing.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PricingCreateRequest {

    @NotNull(message = "providerId不能为空")
    private Long providerId;

    @NotBlank(message = "modelCode不能为空")
    private String modelCode;

    @NotNull(message = "billingType不能为空")
    private Integer billingType;

    @NotBlank(message = "currency不能为空")
    private String currency;

    private BigDecimal inputPricePer1k;
    private BigDecimal outputPricePer1k;
    private BigDecimal requestPrice;
    private BigDecimal filePrice;
    private String effectiveFrom;
    private String effectiveTo;
}
