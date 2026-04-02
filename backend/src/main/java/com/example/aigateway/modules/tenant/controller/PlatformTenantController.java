package com.example.aigateway.modules.tenant.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.tenant.dto.TenantCreateRequest;
import com.example.aigateway.modules.tenant.dto.TenantPageQuery;
import com.example.aigateway.modules.tenant.dto.TenantStatusUpdateRequest;
import com.example.aigateway.modules.tenant.service.TenantService;
import com.example.aigateway.modules.tenant.vo.TenantVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Platform-Tenant")
@RestController
@RequestMapping("/api/platform/tenants")
@RequiredArgsConstructor
public class PlatformTenantController {

    private final TenantService tenantService;

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission('platform:tenant:list')")
    public ApiResponse<PageResponse<TenantVO>> page(TenantPageQuery query) {
        return ApiResponse.success(tenantService.page(query));
    }

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission('platform:tenant:create')")
    public ApiResponse<TenantVO> create(@Valid @RequestBody TenantCreateRequest request) {
        return ApiResponse.success(tenantService.create(request, SecurityUtils.currentUser().getUserId()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("@permissionChecker.hasPermission('platform:tenant:update')")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody TenantStatusUpdateRequest request) {
        tenantService.updateStatus(id, request.getStatus(), SecurityUtils.currentUser().getUserId());
        return ApiResponse.success();
    }
}
