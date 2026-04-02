package com.example.aigateway.modules.user.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.user.dto.TenantUserCreateRequest;
import com.example.aigateway.modules.user.dto.TenantUserPageQuery;
import com.example.aigateway.modules.user.service.TenantUserService;
import com.example.aigateway.modules.user.vo.TenantUserVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tenant-User")
@RestController
@RequestMapping("/api/tenant/users")
@RequiredArgsConstructor
public class TenantUserController {

    private final TenantUserService tenantUserService;

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission('tenant:user:list')")
    public ApiResponse<PageResponse<TenantUserVO>> page(TenantUserPageQuery query) {
        return ApiResponse.success(tenantUserService.page(SecurityUtils.currentUser().getTenantId(), query));
    }

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission('tenant:user:create')")
    public ApiResponse<TenantUserVO> create(@Valid @RequestBody TenantUserCreateRequest request) {
        return ApiResponse.success(tenantUserService.create(
                SecurityUtils.currentUser().getTenantId(),
                SecurityUtils.currentUser().getUserId(),
                request
        ));
    }
}
