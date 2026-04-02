package com.example.aigateway.modules.app.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.app.dto.AppCreateRequest;
import com.example.aigateway.modules.app.dto.AppModelBindingUpdateRequest;
import com.example.aigateway.modules.app.dto.AppPageQuery;
import com.example.aigateway.modules.app.dto.AppUpdateRequest;
import com.example.aigateway.modules.app.service.AppService;
import com.example.aigateway.modules.app.vo.AppDetailVO;
import com.example.aigateway.modules.app.vo.AppVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tenant-App")
@RestController
@RequestMapping("/api/tenant/apps")
@RequiredArgsConstructor
public class TenantAppController {

    private final AppService appService;

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission('tenant:app:list')")
    public ApiResponse<PageResponse<AppVO>> page(AppPageQuery query) {
        return ApiResponse.success(appService.page(SecurityUtils.currentUser().getTenantId(), query));
    }

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission('tenant:app:create')")
    public ApiResponse<AppVO> create(@Valid @RequestBody AppCreateRequest request) {
        return ApiResponse.success(appService.create(SecurityUtils.currentUser().getTenantId(),
                SecurityUtils.currentUser().getUserId(), request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:app:view')")
    public ApiResponse<AppDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(appService.detail(SecurityUtils.currentUser().getTenantId(), id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:app:update')")
    public ApiResponse<AppVO> update(@PathVariable Long id, @Valid @RequestBody AppUpdateRequest request) {
        return ApiResponse.success(appService.update(SecurityUtils.currentUser().getTenantId(),
                SecurityUtils.currentUser().getUserId(), id, request));
    }

    @PutMapping("/{id}/models")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:app:update')")
    public ApiResponse<Void> updateModels(@PathVariable Long id, @Valid @RequestBody AppModelBindingUpdateRequest request) {
        appService.updateBindings(SecurityUtils.currentUser().getTenantId(), SecurityUtils.currentUser().getUserId(), id, request);
        return ApiResponse.success();
    }
}
