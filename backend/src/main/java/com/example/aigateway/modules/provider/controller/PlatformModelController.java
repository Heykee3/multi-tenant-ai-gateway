package com.example.aigateway.modules.provider.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.provider.dto.ModelCreateRequest;
import com.example.aigateway.modules.provider.dto.ModelPageQuery;
import com.example.aigateway.modules.provider.service.ProviderService;
import com.example.aigateway.modules.provider.vo.ModelVO;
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
@RequestMapping("/api/platform/models")
@RequiredArgsConstructor
public class PlatformModelController {

    private final ProviderService providerService;

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission('platform:model:list')")
    public ApiResponse<PageResponse<ModelVO>> page(ModelPageQuery query) {
        return ApiResponse.success(providerService.pageModels(query));
    }

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission('platform:model:create')")
    public ApiResponse<ModelVO> create(@Valid @RequestBody ModelCreateRequest request) {
        return ApiResponse.success(providerService.createModel(request, SecurityUtils.currentUser().getUserId()));
    }
}
