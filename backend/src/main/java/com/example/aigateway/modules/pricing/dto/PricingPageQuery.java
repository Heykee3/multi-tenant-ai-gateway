package com.example.aigateway.modules.pricing.dto;

import com.example.aigateway.common.response.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PricingPageQuery extends PageQuery {

    private Long providerId;
    private String modelCode;
    private Integer enabled;
}
