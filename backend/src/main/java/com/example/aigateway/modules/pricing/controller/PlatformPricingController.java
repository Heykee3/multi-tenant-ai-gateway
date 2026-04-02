package com.example.aigateway.modules.pricing.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.pricing.dto.PricingCreateRequest;
import com.example.aigateway.modules.pricing.dto.PricingPageQuery;
import com.example.aigateway.modules.pricing.service.PricingService;
import com.example.aigateway.modules.pricing.vo.PricingVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Platform-Pricing")
@RestController
@RequestMapping("/api/platform/pricing")
@RequiredArgsConstructor
public class PlatformPricingController {

    private final PricingService pricingService;

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission('platform:pricing:list')")
    public ApiResponse<PageResponse<PricingVO>> page(PricingPageQuery query) {
        return ApiResponse.success(pricingService.page(query));
    }

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission('platform:pricing:create')")
    public ApiResponse<PricingVO> create(@Valid @RequestBody PricingCreateRequest request) {
        return ApiResponse.success(pricingService.create(request, SecurityUtils.currentUser().getUserId()));
    }
}
