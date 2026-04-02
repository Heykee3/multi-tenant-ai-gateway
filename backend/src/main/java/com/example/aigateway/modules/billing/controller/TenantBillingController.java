package com.example.aigateway.modules.billing.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.billing.dto.BillingRecordQuery;
import com.example.aigateway.modules.billing.dto.MonthlyBillQuery;
import com.example.aigateway.modules.billing.service.BillingService;
import com.example.aigateway.modules.billing.vo.BalanceVO;
import com.example.aigateway.modules.billing.vo.BillingRecordVO;
import com.example.aigateway.modules.billing.vo.MonthlyBillVO;
import com.example.aigateway.modules.billing.vo.RechargeRecordVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tenant-Billing")
@RestController
@RequestMapping("/api/tenant")
@RequiredArgsConstructor
public class TenantBillingController {

    private final BillingService billingService;

    @GetMapping("/bills")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:billing:view')")
    public ApiResponse<PageResponse<MonthlyBillVO>> bills(MonthlyBillQuery query) {
        return ApiResponse.success(billingService.bills(SecurityUtils.currentUser().getTenantId(), query));
    }

    @GetMapping("/bills/{id}")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:billing:view')")
    public ApiResponse<MonthlyBillVO> detail(@PathVariable Long id) {
        return ApiResponse.success(billingService.billDetail(SecurityUtils.currentUser().getTenantId(), id));
    }

    @GetMapping("/account/balance")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:billing:view')")
    public ApiResponse<BalanceVO> balance() {
        return ApiResponse.success(billingService.balance(SecurityUtils.currentUser().getTenantId()));
    }

    @GetMapping("/account/records")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:billing:view')")
    public ApiResponse<PageResponse<BillingRecordVO>> records(BillingRecordQuery query) {
        return ApiResponse.success(billingService.billingRecords(SecurityUtils.currentUser().getTenantId(), query));
    }

    @GetMapping("/recharges")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:billing:view')")
    public ApiResponse<PageResponse<RechargeRecordVO>> recharges(@RequestParam(defaultValue = "1") long current,
                                                                 @RequestParam(defaultValue = "20") long size) {
        return ApiResponse.success(billingService.rechargeRecords(SecurityUtils.currentUser().getTenantId(), current, size));
    }
}
