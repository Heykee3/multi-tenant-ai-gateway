package com.example.aigateway.modules.role.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aigateway.modules.auth.vo.MenuVO;
import com.example.aigateway.modules.role.entity.SysPermission;
import com.example.aigateway.modules.role.entity.SysRole;
import com.example.aigateway.modules.role.entity.SysRolePermission;
import com.example.aigateway.modules.role.entity.SysUserRole;
import com.example.aigateway.modules.role.mapper.SysPermissionMapper;
import com.example.aigateway.modules.role.mapper.SysRoleMapper;
import com.example.aigateway.modules.role.mapper.SysRolePermissionMapper;
import com.example.aigateway.modules.role.mapper.SysUserRoleMapper;
import com.example.aigateway.modules.role.service.RolePermissionService;
import com.example.aigateway.modules.role.vo.RoleVO;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RolePermissionServiceImpl implements RolePermissionService {

    private final SysRoleMapper sysRoleMapper;
    private final SysPermissionMapper sysPermissionMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final SysUserRoleMapper sysUserRoleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initializePermissions() {
        Map<String, Long> permissionIdMap = new LinkedHashMap<>();
        List<SysPermission> existing = sysPermissionMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                .isNull(SysPermission::getTenantId)
                .eq(SysPermission::getDeleted, 0));
        existing.forEach(item -> permissionIdMap.put(item.getPermissionCode(), item.getId()));
        for (PermissionSeed seed : permissionSeeds()) {
            SysPermission permission = existing.stream()
                    .filter(item -> Objects.equals(item.getPermissionCode(), seed.getPermissionCode()))
                    .findFirst()
                    .orElseGet(SysPermission::new);
            permission.setTenantId(null);
            permission.setParentId(0L);
            permission.setPermissionName(seed.getPermissionName());
            permission.setPermissionCode(seed.getPermissionCode());
            permission.setPermissionType(seed.getPermissionType());
            permission.setRoutePath(seed.getRoutePath());
            permission.setComponentPath(seed.getComponentPath());
            permission.setIcon(seed.getIcon());
            permission.setSortOrder(seed.getSortOrder());
            permission.setVisible(1);
            permission.setStatus(1);
            permission.setDeleted(0);
            if (permission.getId() == null) {
                sysPermissionMapper.insert(permission);
            } else {
                sysPermissionMapper.updateById(permission);
            }
            permissionIdMap.put(permission.getPermissionCode(), permission.getId());
        }

        List<SysRole> roles = sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>().eq(SysRole::getDeleted, 0));
        for (RoleSeed seed : platformRoleSeeds()) {
            upsertRole(seed, null, roles);
        }
        Long demoTenantId = 1L;
        initializeTenantRoles(demoTenantId);

        roles = sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>().eq(SysRole::getDeleted, 0));
        Map<String, Long> roleIdMap = roles.stream()
                .filter(item -> item.getTenantId() == null)
                .collect(Collectors.toMap(SysRole::getRoleCode, SysRole::getId, (a, b) -> a));
        assignPermissions(roleIdMap, permissionIdMap, platformRolePermissions());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initializeTenantRoles(Long tenantId) {
        List<SysRole> roles = sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getTenantId, tenantId)
                .eq(SysRole::getDeleted, 0));
        for (RoleSeed seed : tenantRoleSeeds()) {
            upsertRole(seed, tenantId, roles);
        }
        Map<String, Long> roleIdMap = sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getTenantId, tenantId)
                        .eq(SysRole::getDeleted, 0))
                .stream()
                .collect(Collectors.toMap(SysRole::getRoleCode, SysRole::getId, (a, b) -> a));
        Map<String, Long> permissionIdMap = sysPermissionMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                        .isNull(SysPermission::getTenantId)
                        .eq(SysPermission::getDeleted, 0))
                .stream()
                .collect(Collectors.toMap(SysPermission::getPermissionCode, SysPermission::getId, (a, b) -> a));
        assignPermissions(roleIdMap, permissionIdMap, tenantRolePermissions(), tenantId);
    }

    @Override
    public List<String> listRoleCodesByUserId(Long userId) {
        List<Long> roleIds = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId))
                .stream()
                .map(SysUserRole::getRoleId)
                .toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return sysRoleMapper.selectBatchIds(roleIds).stream()
                .filter(item -> item.getDeleted() == 0)
                .map(SysRole::getRoleCode)
                .toList();
    }

    @Override
    public List<String> listPermissionCodesByUserId(Long userId) {
        List<Long> roleIds = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId))
                .stream()
                .map(SysUserRole::getRoleId)
                .toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }
        List<Long> permissionIds = sysRolePermissionMapper.selectList(new LambdaQueryWrapper<SysRolePermission>()
                        .in(SysRolePermission::getRoleId, roleIds))
                .stream()
                .map(SysRolePermission::getPermissionId)
                .distinct()
                .toList();
        if (permissionIds.isEmpty()) {
            return List.of();
        }
        return sysPermissionMapper.selectBatchIds(permissionIds).stream()
                .filter(item -> item.getDeleted() == 0 && item.getStatus() == 1)
                .sorted(Comparator.comparing(SysPermission::getSortOrder))
                .map(SysPermission::getPermissionCode)
                .toList();
    }

    @Override
    public List<MenuVO> listMenusByUserId(Long userId) {
        Set<String> permissionCodes = new LinkedHashSet<>(listPermissionCodesByUserId(userId));
        List<SysPermission> permissions = sysPermissionMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                        .isNull(SysPermission::getTenantId)
                        .eq(SysPermission::getDeleted, 0)
                        .eq(SysPermission::getStatus, 1))
                .stream()
                .filter(item -> item.getPermissionType() != null && item.getPermissionType() <= 2)
                .filter(item -> permissionCodes.contains(item.getPermissionCode()))
                .sorted(Comparator.comparing(SysPermission::getSortOrder))
                .toList();
        List<MenuVO> flatMenus = permissions.stream().map(this::toMenuVO).toList();
        Map<Long, MenuVO> menuMap = flatMenus.stream().collect(Collectors.toMap(MenuVO::getId, Function.identity(), (a, b) -> a));
        List<MenuVO> roots = new ArrayList<>();
        for (MenuVO menu : flatMenus) {
            if (menu.getParentId() == null || menu.getParentId() == 0 || !menuMap.containsKey(menu.getParentId())) {
                roots.add(menu);
                continue;
            }
            MenuVO parent = menuMap.get(menu.getParentId());
            if (parent.getChildren() == null) {
                parent.setChildren(new ArrayList<>());
            }
            parent.getChildren().add(menu);
        }
        return roots;
    }

    @Override
    public List<RoleVO> listTenantRoles(Long tenantId) {
        return sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getTenantId, tenantId)
                        .eq(SysRole::getDeleted, 0)
                        .eq(SysRole::getStatus, 1)
                        .orderByAsc(SysRole::getId))
                .stream()
                .map(this::toRoleVO)
                .toList();
    }

    private void upsertRole(RoleSeed seed, Long tenantId, List<SysRole> existingRoles) {
        SysRole role = existingRoles.stream()
                .filter(item -> Objects.equals(item.getTenantId(), tenantId) && Objects.equals(item.getRoleCode(), seed.getRoleCode()))
                .findFirst()
                .orElseGet(SysRole::new);
        role.setTenantId(tenantId);
        role.setRoleCode(seed.getRoleCode());
        role.setRoleName(seed.getRoleName());
        role.setRoleScope(seed.getRoleScope());
        role.setStatus(1);
        role.setRemark(seed.getRemark());
        role.setDeleted(0);
        if (role.getId() == null) {
            sysRoleMapper.insert(role);
            existingRoles.add(role);
        } else {
            sysRoleMapper.updateById(role);
        }
    }

    private void assignPermissions(Map<String, Long> roleIdMap, Map<String, Long> permissionIdMap,
                                   Map<String, List<String>> mapping) {
        assignPermissions(roleIdMap, permissionIdMap, mapping, null);
    }

    private void assignPermissions(Map<String, Long> roleIdMap, Map<String, Long> permissionIdMap,
                                   Map<String, List<String>> mapping, Long tenantId) {
        for (Map.Entry<String, List<String>> entry : mapping.entrySet()) {
            Long roleId = roleIdMap.get(entry.getKey());
            if (roleId == null) {
                continue;
            }
            for (String permissionCode : entry.getValue()) {
                Long permissionId = permissionIdMap.get(permissionCode);
                if (permissionId == null) {
                    continue;
                }
                Long count = sysRolePermissionMapper.selectCount(new LambdaQueryWrapper<SysRolePermission>()
                        .eq(SysRolePermission::getRoleId, roleId)
                        .eq(SysRolePermission::getPermissionId, permissionId));
                if (count == 0) {
                    SysRolePermission relation = new SysRolePermission();
                    relation.setTenantId(tenantId);
                    relation.setRoleId(roleId);
                    relation.setPermissionId(permissionId);
                    sysRolePermissionMapper.insert(relation);
                }
            }
        }
    }

    private MenuVO toMenuVO(SysPermission permission) {
        MenuVO vo = new MenuVO();
        vo.setId(permission.getId());
        vo.setParentId(permission.getParentId());
        vo.setName(permission.getPermissionName());
        vo.setPath(permission.getRoutePath());
        vo.setComponent(permission.getComponentPath());
        vo.setIcon(permission.getIcon());
        vo.setSortOrder(permission.getSortOrder());
        return vo;
    }

    private RoleVO toRoleVO(SysRole role) {
        RoleVO vo = new RoleVO();
        vo.setId(role.getId());
        vo.setRoleCode(role.getRoleCode());
        vo.setRoleName(role.getRoleName());
        vo.setStatus(role.getStatus());
        return vo;
    }

    private List<PermissionSeed> permissionSeeds() {
        return List.of(
                new PermissionSeed("租户管理", "platform:tenant:list", 2, "/platform/tenants", "platform/tenant/index", "OfficeBuilding", 10),
                new PermissionSeed("创建租户", "platform:tenant:create", 3, null, null, null, 11),
                new PermissionSeed("更新租户", "platform:tenant:update", 3, null, null, null, 12),
                new PermissionSeed("模型提供方", "platform:provider:list", 2, "/platform/providers", "platform/provider/index", "Connection", 20),
                new PermissionSeed("创建提供方", "platform:provider:create", 3, null, null, null, 21),
                new PermissionSeed("模型定义", "platform:model:list", 2, "/platform/models", "platform/model/index", "Cpu", 30),
                new PermissionSeed("创建模型", "platform:model:create", 3, null, null, null, 31),
                new PermissionSeed("价格策略", "platform:pricing:list", 2, "/platform/pricing", "platform/pricing/index", "Coin", 40),
                new PermissionSeed("创建价格", "platform:pricing:create", 3, null, null, null, 41),
                new PermissionSeed("平台审计", "platform:audit:list", 2, "/platform/audits", "platform/audit/index", "Document", 50),
                new PermissionSeed("租户工作台", "tenant:dashboard:view", 2, "/tenant/dashboard", "tenant/dashboard/index", "DataAnalysis", 100),
                new PermissionSeed("应用管理", "tenant:app:list", 2, "/tenant/apps", "tenant/app/index", "Grid", 110),
                new PermissionSeed("创建应用", "tenant:app:create", 3, null, null, null, 111),
                new PermissionSeed("查看应用", "tenant:app:view", 3, null, null, null, 112),
                new PermissionSeed("更新应用", "tenant:app:update", 3, null, null, null, 113),
                new PermissionSeed("API Key 管理", "tenant:apikey:list", 2, "/tenant/api-keys", "tenant/apikey/index", "Key", 120),
                new PermissionSeed("创建 API Key", "tenant:apikey:create", 3, null, null, null, 121),
                new PermissionSeed("更新 API Key", "tenant:apikey:update", 3, null, null, null, 122),
                new PermissionSeed("删除 API Key", "tenant:apikey:delete", 3, null, null, null, 123),
                new PermissionSeed("用量趋势", "tenant:usage:view", 2, "/tenant/usage/summary", "tenant/usage/summary", "TrendCharts", 130),
                new PermissionSeed("调用日志列表", "tenant:usage:log:list", 3, null, null, null, 131),
                new PermissionSeed("调用日志详情", "tenant:usage:log:view", 3, null, null, null, 132),
                new PermissionSeed("账务中心", "tenant:billing:view", 2, "/tenant/bills", "tenant/billing/index", "Wallet", 140),
                new PermissionSeed("文件中心", "tenant:file:list", 2, "/tenant/files", "tenant/file/index", "Folder", 150),
                new PermissionSeed("上传文件", "tenant:file:upload", 3, null, null, null, 151),
                new PermissionSeed("任务中心", "tenant:task:list", 2, "/tenant/tasks", "tenant/task/index", "List", 160),
                new PermissionSeed("创建任务", "tenant:task:create", 3, null, null, null, 161),
                new PermissionSeed("查看任务", "tenant:task:view", 3, null, null, null, 162),
                new PermissionSeed("重试任务", "tenant:task:retry", 3, null, null, null, 163),
                new PermissionSeed("成员管理", "tenant:user:list", 2, "/tenant/users", "tenant/user/index", "User", 170),
                new PermissionSeed("创建成员", "tenant:user:create", 3, null, null, null, 171),
                new PermissionSeed("角色列表", "tenant:role:list", 3, null, null, null, 172),
                new PermissionSeed("租户审计", "tenant:audit:list", 2, "/tenant/audits", "tenant/audit/index", "Tickets", 180)
        );
    }

    private List<RoleSeed> platformRoleSeeds() {
        return List.of(
                new RoleSeed("PLATFORM_ADMIN", "平台管理员", 1, "平台管理员"),
                new RoleSeed("PLATFORM_OPERATOR", "平台运营", 1, "平台运营")
        );
    }

    private List<RoleSeed> tenantRoleSeeds() {
        return List.of(
                new RoleSeed("TENANT_ADMIN", "租户管理员", 2, "租户管理员"),
                new RoleSeed("TENANT_DEVELOPER", "租户开发者", 2, "租户开发者"),
                new RoleSeed("TENANT_FINANCE", "租户财务", 2, "租户财务"),
                new RoleSeed("TENANT_AUDITOR", "租户审计员", 2, "租户审计员")
        );
    }

    private Map<String, List<String>> platformRolePermissions() {
        List<String> all = permissionSeeds().stream()
                .map(PermissionSeed::getPermissionCode)
                .filter(code -> code.startsWith("platform:"))
                .toList();
        return Map.of(
                "PLATFORM_ADMIN", all,
                "PLATFORM_OPERATOR", List.of("platform:tenant:list", "platform:provider:list",
                        "platform:model:list", "platform:pricing:list", "platform:audit:list")
        );
    }

    private Map<String, List<String>> tenantRolePermissions() {
        List<String> all = permissionSeeds().stream()
                .map(PermissionSeed::getPermissionCode)
                .filter(code -> code.startsWith("tenant:"))
                .toList();
        return Map.of(
                "TENANT_ADMIN", all,
                "TENANT_DEVELOPER", List.of(
                        "tenant:dashboard:view", "tenant:app:list", "tenant:app:create", "tenant:app:view", "tenant:app:update",
                        "tenant:apikey:list", "tenant:apikey:create", "tenant:apikey:update", "tenant:apikey:delete",
                        "tenant:usage:view", "tenant:usage:log:list", "tenant:usage:log:view",
                        "tenant:file:list", "tenant:file:upload", "tenant:task:list", "tenant:task:create", "tenant:task:view", "tenant:task:retry",
                        "tenant:role:list"
                ),
                "TENANT_FINANCE", List.of(
                        "tenant:dashboard:view", "tenant:usage:view", "tenant:usage:log:list", "tenant:usage:log:view",
                        "tenant:billing:view", "tenant:audit:list"
                ),
                "TENANT_AUDITOR", List.of(
                        "tenant:dashboard:view", "tenant:usage:view", "tenant:usage:log:list", "tenant:usage:log:view", "tenant:audit:list"
                )
        );
    }

    @Getter
    private static class PermissionSeed {
        private final String permissionName;
        private final String permissionCode;
        private final Integer permissionType;
        private final String routePath;
        private final String componentPath;
        private final String icon;
        private final Integer sortOrder;

        private PermissionSeed(String permissionName, String permissionCode, Integer permissionType,
                               String routePath, String componentPath, String icon, Integer sortOrder) {
            this.permissionName = permissionName;
            this.permissionCode = permissionCode;
            this.permissionType = permissionType;
            this.routePath = routePath;
            this.componentPath = componentPath;
            this.icon = icon;
            this.sortOrder = sortOrder;
        }
    }

    @Getter
    private static class RoleSeed {
        private final String roleCode;
        private final String roleName;
        private final Integer roleScope;
        private final String remark;

        private RoleSeed(String roleCode, String roleName, Integer roleScope, String remark) {
            this.roleCode = roleCode;
            this.roleName = roleName;
            this.roleScope = roleScope;
            this.remark = remark;
        }
    }
}
