package com.example.aigateway.modules.audit.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.audit.dto.AuditPageQuery;
import com.example.aigateway.modules.audit.service.AuditService;
import com.example.aigateway.modules.audit.vo.AuditVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tenant-Audit")
@RestController
@RequestMapping("/api/tenant/audits")
@RequiredArgsConstructor
public class TenantAuditController {

    private final AuditService auditService;

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission('tenant:audit:list')")
    public ApiResponse<PageResponse<AuditVO>> page(AuditPageQuery query) {
        return ApiResponse.success(auditService.pageTenant(SecurityUtils.currentUser().getTenantId(), query));
    }
}
