package com.example.aigateway.modules.role.service;

import com.example.aigateway.modules.auth.vo.MenuVO;
import com.example.aigateway.modules.role.vo.RoleVO;
import java.util.List;

public interface RolePermissionService {

    void initializePermissions();

    void initializeTenantRoles(Long tenantId);

    List<String> listRoleCodesByUserId(Long userId);

    List<String> listPermissionCodesByUserId(Long userId);

    List<MenuVO> listMenusByUserId(Long userId);

    List<RoleVO> listTenantRoles(Long tenantId);
}
