package com.example.aigateway.modules.usage.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.usage.service.UsageService;
import com.example.aigateway.modules.usage.vo.DashboardSummaryVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tenant-App")
@RestController
@RequestMapping("/api/tenant/dashboard")
@RequiredArgsConstructor
public class TenantDashboardController {

    private final UsageService usageService;

    @GetMapping("/summary")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:dashboard:view')")
    public ApiResponse<DashboardSummaryVO> summary() {
        return ApiResponse.success(usageService.dashboardSummary(SecurityUtils.currentUser().getTenantId()));
    }
}
