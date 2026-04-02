package com.example.aigateway.modules.usage.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.usage.dto.UsageLogQuery;
import com.example.aigateway.modules.usage.dto.UsageSummaryQuery;
import com.example.aigateway.modules.usage.service.UsageService;
import com.example.aigateway.modules.usage.vo.UsageDetailVO;
import com.example.aigateway.modules.usage.vo.UsageLogVO;
import com.example.aigateway.modules.usage.vo.UsageTrendVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tenant-Usage")
@RestController
@RequestMapping("/api/tenant/usage")
@RequiredArgsConstructor
public class TenantUsageController {

    private final UsageService usageService;

    @GetMapping("/summary")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:usage:view')")
    public ApiResponse<UsageTrendVO> summary(@Valid UsageSummaryQuery query) {
        return ApiResponse.success(usageService.summary(SecurityUtils.currentUser().getTenantId(), query));
    }

    @GetMapping("/logs")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:usage:log:list')")
    public ApiResponse<PageResponse<UsageLogVO>> logs(UsageLogQuery query) {
        return ApiResponse.success(usageService.logs(SecurityUtils.currentUser().getTenantId(), query));
    }

    @GetMapping("/logs/{id}")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:usage:log:view')")
    public ApiResponse<UsageDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(usageService.detail(SecurityUtils.currentUser().getTenantId(), id));
    }
}
