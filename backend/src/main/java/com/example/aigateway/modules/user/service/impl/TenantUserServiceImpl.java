package com.example.aigateway.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.util.DateTimeUtils;
import com.example.aigateway.modules.audit.service.AuditService;
import com.example.aigateway.modules.role.entity.SysRole;
import com.example.aigateway.modules.role.entity.SysUserRole;
import com.example.aigateway.modules.role.mapper.SysRoleMapper;
import com.example.aigateway.modules.role.mapper.SysUserRoleMapper;
import com.example.aigateway.modules.user.dto.TenantUserCreateRequest;
import com.example.aigateway.modules.user.dto.TenantUserPageQuery;
import com.example.aigateway.modules.user.entity.SysUser;
import com.example.aigateway.modules.user.entity.TenantUser;
import com.example.aigateway.modules.user.mapper.SysUserMapper;
import com.example.aigateway.modules.user.mapper.TenantUserMapper;
import com.example.aigateway.modules.user.service.TenantUserService;
import com.example.aigateway.modules.user.vo.TenantUserVO;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TenantUserServiceImpl implements TenantUserService {

    private final SysUserMapper sysUserMapper;
    private final TenantUserMapper tenantUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    @Override
    public PageResponse<TenantUserVO> page(Long tenantId, TenantUserPageQuery query) {
        LambdaQueryWrapper<TenantUser> memberWrapper = new LambdaQueryWrapper<TenantUser>().eq(TenantUser::getTenantId, tenantId);
        List<Long> userIds = tenantUserMapper.selectList(memberWrapper).stream().map(TenantUser::getUserId).toList();
        if (userIds.isEmpty()) {
            return PageResponse.empty(query.getCurrent(), query.getSize());
        }
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .in(SysUser::getId, userIds)
                .eq(SysUser::getDeleted, 0)
                .eq(query.getStatus() != null, SysUser::getStatus, query.getStatus())
                .and(StringUtils.isNotBlank(query.getKeyword()), item -> item
                        .like(SysUser::getUsername, query.getKeyword())
                        .or()
                        .like(SysUser::getNickname, query.getKeyword()))
                .orderByDesc(SysUser::getCreatedAt);
        Page<SysUser> page = sysUserMapper.selectPage(query.toPage(), wrapper);
        Map<Long, List<String>> roleNames = loadRoleNames(page.getRecords().stream().map(SysUser::getId).toList());
        List<TenantUserVO> records = page.getRecords().stream().map(user -> toVO(user, roleNames.get(user.getId()))).toList();
        return PageResponse.<TenantUserVO>builder()
                .records(records)
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TenantUserVO create(Long tenantId, Long operatorId, TenantUserCreateRequest request) {
        long count = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername())
                .eq(SysUser::getDeleted, 0));
        if (count > 0) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "用户名已存在");
        }
        List<SysRole> roles = sysRoleMapper.selectBatchIds(request.getRoleIds());
        if (roles.size() != request.getRoleIds().size() || roles.stream().anyMatch(item -> !tenantId.equals(item.getTenantId()))) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "角色非法");
        }
        SysUser user = new SysUser();
        user.setTenantId(tenantId);
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setUserType(2);
        user.setStatus(1);
        user.setDeleted(0);
        user.setCreatedBy(operatorId);
        user.setUpdatedBy(operatorId);
        sysUserMapper.insert(user);

        TenantUser tenantUser = new TenantUser();
        tenantUser.setTenantId(tenantId);
        tenantUser.setUserId(user.getId());
        tenantUser.setMemberStatus(1);
        tenantUserMapper.insert(tenantUser);

        for (Long roleId : request.getRoleIds()) {
            SysUserRole relation = new SysUserRole();
            relation.setTenantId(tenantId);
            relation.setUserId(user.getId());
            relation.setRoleId(roleId);
            sysUserRoleMapper.insert(relation);
        }
        TenantUserVO vo = toVO(user, roles.stream().map(SysRole::getRoleName).toList());
        auditService.record(tenantId, operatorId, null, "TENANT_USER", "CREATE", "user", String.valueOf(user.getId()), true, null, request, vo);
        return vo;
    }

    private Map<Long, List<String>> loadRoleNames(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, SysRole> roleMap = sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>().eq(SysRole::getDeleted, 0))
                .stream()
                .collect(Collectors.toMap(SysRole::getId, item -> item, (a, b) -> a));
        return sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>().in(SysUserRole::getUserId, userIds))
                .stream()
                .collect(Collectors.groupingBy(SysUserRole::getUserId,
                        Collectors.mapping(item -> roleMap.get(item.getRoleId()).getRoleName(), Collectors.toList())));
    }

    private TenantUserVO toVO(SysUser user, List<String> roleNames) {
        TenantUserVO vo = new TenantUserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setStatus(user.getStatus());
        vo.setRoleNames(roleNames == null ? List.of() : roleNames);
        vo.setCreatedAt(DateTimeUtils.format(user.getCreatedAt()));
        return vo;
    }
}
