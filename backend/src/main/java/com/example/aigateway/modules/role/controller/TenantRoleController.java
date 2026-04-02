package com.example.aigateway.modules.role.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.role.service.RolePermissionService;
import com.example.aigateway.modules.role.vo.RoleVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tenant-User")
@RestController
@RequestMapping("/api/tenant/roles")
@RequiredArgsConstructor
public class TenantRoleController {

    private final RolePermissionService rolePermissionService;

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission('tenant:role:list')")
    public ApiResponse<List<RoleVO>> list() {
        return ApiResponse.success(rolePermissionService.listTenantRoles(SecurityUtils.currentUser().getTenantId()));
    }
}
