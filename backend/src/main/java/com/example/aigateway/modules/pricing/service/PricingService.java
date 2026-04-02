package com.example.aigateway.modules.pricing.service;

import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.modules.pricing.dto.PricingCreateRequest;
import com.example.aigateway.modules.pricing.dto.PricingPageQuery;
import com.example.aigateway.modules.pricing.entity.ModelPricing;
import com.example.aigateway.modules.pricing.vo.PricingVO;

public interface PricingService {

    PageResponse<PricingVO> page(PricingPageQuery query);

    PricingVO create(PricingCreateRequest request, Long operatorId);

    ModelPricing findEffectivePricing(Long providerId, String modelCode);
}
