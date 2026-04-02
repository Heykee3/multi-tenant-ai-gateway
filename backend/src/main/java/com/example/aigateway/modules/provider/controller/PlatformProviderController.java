package com.example.aigateway.modules.provider.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.provider.dto.ProviderCreateRequest;
import com.example.aigateway.modules.provider.dto.ProviderPageQuery;
import com.example.aigateway.modules.provider.service.ProviderService;
import com.example.aigateway.modules.provider.vo.ProviderVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Platform-Provider")
@RestController
@RequestMapping("/api/platform/providers")
@RequiredArgsConstructor
public class PlatformProviderController {

    private final ProviderService providerService;

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission('platform:provider:list')")
    public ApiResponse<PageResponse<ProviderVO>> page(ProviderPageQuery query) {
        return ApiResponse.success(providerService.pageProviders(query));
    }

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission('platform:provider:create')")
    public ApiResponse<ProviderVO> create(@Valid @RequestBody ProviderCreateRequest request) {
        return ApiResponse.success(providerService.createProvider(request, SecurityUtils.currentUser().getUserId()));
    }
}
