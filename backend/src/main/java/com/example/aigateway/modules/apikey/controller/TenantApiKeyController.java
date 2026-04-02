package com.example.aigateway.modules.apikey.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.apikey.dto.ApiKeyCreateRequest;
import com.example.aigateway.modules.apikey.dto.ApiKeyPageQuery;
import com.example.aigateway.modules.apikey.dto.ApiKeyStatusUpdateRequest;
import com.example.aigateway.modules.apikey.service.ApiKeyService;
import com.example.aigateway.modules.apikey.vo.ApiKeySecretVO;
import com.example.aigateway.modules.apikey.vo.ApiKeyVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tenant-ApiKey")
@RestController
@RequestMapping("/api/tenant/api-keys")
@RequiredArgsConstructor
public class TenantApiKeyController {

    private final ApiKeyService apiKeyService;

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission('tenant:apikey:list')")
    public ApiResponse<PageResponse<ApiKeyVO>> page(ApiKeyPageQuery query) {
        return ApiResponse.success(apiKeyService.page(SecurityUtils.currentUser().getTenantId(), query));
    }

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission('tenant:apikey:create')")
    public ApiResponse<ApiKeySecretVO> create(@Valid @RequestBody ApiKeyCreateRequest request) {
        return ApiResponse.success(apiKeyService.create(SecurityUtils.currentUser().getTenantId(),
                SecurityUtils.currentUser().getUserId(), request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:apikey:update')")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody ApiKeyStatusUpdateRequest request) {
        apiKeyService.updateStatus(SecurityUtils.currentUser().getTenantId(), SecurityUtils.currentUser().getUserId(), id, request.getStatus());
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:apikey:delete')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        apiKeyService.delete(SecurityUtils.currentUser().getTenantId(), SecurityUtils.currentUser().getUserId(), id);
        return ApiResponse.success();
    }
}
