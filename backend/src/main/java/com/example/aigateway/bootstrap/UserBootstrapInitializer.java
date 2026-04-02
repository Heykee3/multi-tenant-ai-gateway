package com.example.aigateway.bootstrap;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aigateway.modules.role.entity.SysRole;
import com.example.aigateway.modules.role.entity.SysUserRole;
import com.example.aigateway.modules.role.mapper.SysRoleMapper;
import com.example.aigateway.modules.role.mapper.SysUserRoleMapper;
import com.example.aigateway.modules.tenant.entity.Tenant;
import com.example.aigateway.modules.tenant.mapper.TenantMapper;
import com.example.aigateway.modules.user.entity.SysUser;
import com.example.aigateway.modules.user.entity.TenantUser;
import com.example.aigateway.modules.user.mapper.SysUserMapper;
import com.example.aigateway.modules.user.mapper.TenantUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(2)
@RequiredArgsConstructor
public class UserBootstrapInitializer implements ApplicationRunner {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final TenantUserMapper tenantUserMapper;
    private final TenantMapper tenantMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        Tenant demoTenant = tenantMapper.selectOne(new LambdaQueryWrapper<Tenant>()
                .eq(Tenant::getTenantCode, "demo-tenant")
                .eq(Tenant::getDeleted, 0)
                .last("LIMIT 1"));
        if (demoTenant == null) {
            return;
        }
        createOrUpdatePlatformUser("platform_admin", "Admin@123456", "平台管理员", "PLATFORM_ADMIN");
        createOrUpdateTenantUser(demoTenant.getId(), "tenant_admin", "Admin@123456", "租户管理员", "TENANT_ADMIN");
        createOrUpdateTenantUser(demoTenant.getId(), "tenant_dev", "Dev@123456", "租户开发者", "TENANT_DEVELOPER");
        createOrUpdateTenantUser(demoTenant.getId(), "tenant_finance", "Finance@123456", "租户财务", "TENANT_FINANCE");
    }

    private void createOrUpdatePlatformUser(String username, String rawPassword, String nickname, String roleCode) {
        SysUser user = upsertUser(username, rawPassword, nickname, null, 1);
        SysRole role = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .isNull(SysRole::getTenantId)
                .eq(SysRole::getRoleCode, roleCode)
                .eq(SysRole::getDeleted, 0)
                .last("LIMIT 1"));
        bindRole(user.getId(), null, role.getId());
    }

    private void createOrUpdateTenantUser(Long tenantId, String username, String rawPassword, String nickname, String roleCode) {
        SysUser user = upsertUser(username, rawPassword, nickname, tenantId, 2);
        SysRole role = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getTenantId, tenantId)
                .eq(SysRole::getRoleCode, roleCode)
                .eq(SysRole::getDeleted, 0)
                .last("LIMIT 1"));
        bindRole(user.getId(), tenantId, role.getId());
        Long memberCount = tenantUserMapper.selectCount(new LambdaQueryWrapper<TenantUser>()
                .eq(TenantUser::getTenantId, tenantId)
                .eq(TenantUser::getUserId, user.getId()));
        if (memberCount == 0) {
            TenantUser tenantUser = new TenantUser();
            tenantUser.setTenantId(tenantId);
            tenantUser.setUserId(user.getId());
            tenantUser.setMemberStatus(1);
            tenantUserMapper.insert(tenantUser);
        }
    }

    private SysUser upsertUser(String username, String rawPassword, String nickname, Long tenantId, Integer userType) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .last("LIMIT 1"));
        if (user == null) {
            user = new SysUser();
            user.setUsername(username);
            user.setDeleted(0);
        }
        user.setTenantId(tenantId);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setNickname(nickname);
        user.setUserType(userType);
        user.setStatus(1);
        if (user.getId() == null) {
            sysUserMapper.insert(user);
        } else {
            sysUserMapper.updateById(user);
        }
        return user;
    }

    private void bindRole(Long userId, Long tenantId, Long roleId) {
        Long count = sysUserRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId)
                .eq(SysUserRole::getRoleId, roleId));
        if (count == 0) {
            SysUserRole relation = new SysUserRole();
            relation.setTenantId(tenantId);
            relation.setUserId(userId);
            relation.setRoleId(roleId);
            sysUserRoleMapper.insert(relation);
        }
    }
}
