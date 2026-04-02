package com.example.aigateway.modules.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aigateway.common.constant.SecurityConstants;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import com.example.aigateway.common.security.JwtService;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.common.security.UserPrincipal;
import com.example.aigateway.modules.audit.service.AuditService;
import com.example.aigateway.modules.auth.dto.LoginRequest;
import com.example.aigateway.modules.auth.service.AuthService;
import com.example.aigateway.modules.auth.vo.CurrentUserVO;
import com.example.aigateway.modules.auth.vo.LoginResponseVO;
import com.example.aigateway.modules.auth.vo.ProfileVO;
import com.example.aigateway.modules.role.service.RolePermissionService;
import com.example.aigateway.modules.tenant.entity.Tenant;
import com.example.aigateway.modules.tenant.mapper.TenantMapper;
import com.example.aigateway.modules.tenant.service.TenantService;
import com.example.aigateway.modules.user.entity.SysUser;
import com.example.aigateway.modules.user.mapper.SysUserMapper;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final TenantMapper tenantMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RolePermissionService rolePermissionService;
    private final TenantService tenantService;
    private final AuditService auditService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponseVO login(LoginRequest request, String clientIp) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername())
                .eq(SysUser::getDeleted, 0)
                .last("LIMIT 1"));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCodeEnum.UNAUTHORIZED, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ErrorCodeEnum.UNAUTHORIZED, "账号已禁用");
        }

        String tenantName = "平台";
        Long tenantId = user.getTenantId() == null ? 0L : user.getTenantId();
        if (user.getUserType() != null && user.getUserType() == 2) {
            if (StringUtils.isBlank(request.getTenantCode())) {
                throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "tenantCode不能为空");
            }
            Tenant tenant = tenantMapper.selectById(user.getTenantId());
            if (tenant == null || tenant.getDeleted() == 1 || !request.getTenantCode().equals(tenant.getTenantCode())) {
                throw new BusinessException(ErrorCodeEnum.UNAUTHORIZED, "租户不存在或不匹配");
            }
            if (tenant.getStatus() != 1) {
                throw new BusinessException(ErrorCodeEnum.TENANT_DISABLED);
            }
            tenantId = tenant.getId();
            tenantName = tenant.getTenantName();
        }

        List<String> roles = rolePermissionService.listRoleCodesByUserId(user.getId());
        List<String> permissions = rolePermissionService.listPermissionCodesByUserId(user.getId());
        UserPrincipal principal = UserPrincipal.builder()
                .userId(user.getId())
                .tenantId(tenantId)
                .tenantName(tenantName)
                .username(user.getUsername())
                .userType(user.getUserType())
                .roles(roles)
                .permissions(permissions)
                .build();
        user.setLastLoginAt(LocalDateTime.now());
        user.setLastLoginIp(clientIp);
        sysUserMapper.updateById(user);

        LoginResponseVO response = new LoginResponseVO();
        response.setAccessToken(jwtService.generateToken(principal));
        response.setRefreshToken(SecurityConstants.API_KEY_PREFIX + java.util.UUID.randomUUID());
        response.setExpiresIn(jwtService.getExpireSeconds());
        response.setUserInfo(buildCurrentUserVO(principal, user.getNickname()));
        auditService.record(tenantId == 0 ? null : tenantId, user.getId(), user.getUsername(),
                "AUTH", "LOGIN", "user", String.valueOf(user.getId()), true, null, request, response);
        return response;
    }

    @Override
    public ProfileVO profile() {
        UserPrincipal principal = SecurityUtils.currentUser();
        SysUser user = sysUserMapper.selectById(principal.getUserId());
        ProfileVO profile = new ProfileVO();
        profile.setUserInfo(buildCurrentUserVO(principal, user == null ? principal.getUsername() : user.getNickname()));
        profile.setMenus(rolePermissionService.listMenusByUserId(principal.getUserId()));
        profile.setPermissions(rolePermissionService.listPermissionCodesByUserId(principal.getUserId()));
        profile.setCurrentTenant(tenantService.getSimpleById(principal.getTenantId()));
        return profile;
    }

    @Override
    public void logout() {
        UserPrincipal principal = SecurityUtils.currentUser();
        auditService.record(principal.getTenantId() == 0 ? null : principal.getTenantId(), principal.getUserId(), principal.getUsername(),
                "AUTH", "LOGOUT", "user", String.valueOf(principal.getUserId()), true, null, null, null);
    }

    private CurrentUserVO buildCurrentUserVO(UserPrincipal principal, String nickname) {
        CurrentUserVO vo = new CurrentUserVO();
        vo.setId(principal.getUserId());
        vo.setUsername(principal.getUsername());
        vo.setNickname(nickname);
        vo.setTenantId(principal.getTenantId());
        vo.setTenantName(principal.getTenantName());
        vo.setRoles(principal.getRoles());
        vo.setPermissions(principal.getPermissions());
        return vo;
    }
}
