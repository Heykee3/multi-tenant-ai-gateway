package com.example.aigateway.modules.tenant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.util.DateTimeUtils;
import com.example.aigateway.modules.audit.service.AuditService;
import com.example.aigateway.modules.role.service.RolePermissionService;
import com.example.aigateway.modules.tenant.dto.TenantCreateRequest;
import com.example.aigateway.modules.tenant.dto.TenantPageQuery;
import com.example.aigateway.modules.tenant.entity.Tenant;
import com.example.aigateway.modules.tenant.mapper.TenantMapper;
import com.example.aigateway.modules.tenant.service.TenantService;
import com.example.aigateway.modules.tenant.vo.TenantSimpleVO;
import com.example.aigateway.modules.tenant.vo.TenantVO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TenantServiceImpl implements TenantService {

    private final TenantMapper tenantMapper;
    private final RolePermissionService rolePermissionService;
    private final AuditService auditService;

    @Override
    public PageResponse<TenantVO> page(TenantPageQuery query) {
        LambdaQueryWrapper<Tenant> wrapper = new LambdaQueryWrapper<Tenant>()
                .eq(Tenant::getDeleted, 0)
                .like(StringUtils.isNotBlank(query.getTenantName()), Tenant::getTenantName, query.getTenantName())
                .eq(query.getStatus() != null, Tenant::getStatus, query.getStatus())
                .orderByDesc(Tenant::getCreatedAt);
        Page<Tenant> page = tenantMapper.selectPage(query.toPage(), wrapper);
        List<TenantVO> records = page.getRecords().stream().map(this::toVO).toList();
        return PageResponse.<TenantVO>builder()
                .records(records)
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TenantVO create(TenantCreateRequest request, Long operatorId) {
        long count = tenantMapper.selectCount(new LambdaQueryWrapper<Tenant>()
                .eq(Tenant::getTenantCode, request.getTenantCode())
                .eq(Tenant::getDeleted, 0));
        if (count > 0) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "tenantCode已存在");
        }
        Tenant tenant = new Tenant();
        tenant.setTenantCode(request.getTenantCode());
        tenant.setTenantName(request.getTenantName());
        tenant.setContactName(request.getContactName());
        tenant.setContactPhone(request.getContactPhone());
        tenant.setContactEmail(request.getContactEmail());
        tenant.setStatus(1);
        tenant.setCreditStatus(1);
        tenant.setDefaultDailyQuota(request.getDefaultDailyQuota());
        tenant.setRemark(request.getRemark());
        tenant.setDeleted(0);
        tenant.setCreatedBy(operatorId);
        tenant.setUpdatedBy(operatorId);
        tenantMapper.insert(tenant);
        rolePermissionService.initializeTenantRoles(tenant.getId());
        TenantVO vo = toVO(tenant);
        auditService.record(null, operatorId, null, "TENANT", "CREATE", "tenant", String.valueOf(tenant.getId()), true, null, request, vo);
        return vo;
    }

    @Override
    public void updateStatus(Long id, Integer status, Long operatorId) {
        Tenant tenant = requireTenant(id);
        tenant.setStatus(status);
        tenant.setUpdatedBy(operatorId);
        tenantMapper.updateById(tenant);
        auditService.record(null, operatorId, null, "TENANT", "UPDATE_STATUS", "tenant", String.valueOf(id), true, null, status, null);
    }

    @Override
    public TenantSimpleVO getSimpleById(Long tenantId) {
        if (tenantId == null || tenantId == 0L) {
            TenantSimpleVO vo = new TenantSimpleVO();
            vo.setId(0L);
            vo.setTenantCode("platform");
            vo.setTenantName("平台");
            return vo;
        }
        Tenant tenant = requireTenant(tenantId);
        return toSimpleVO(tenant);
    }

    @Override
    public TenantSimpleVO getSimpleByCode(String tenantCode) {
        Tenant tenant = tenantMapper.selectOne(new LambdaQueryWrapper<Tenant>()
                .eq(Tenant::getTenantCode, tenantCode)
                .eq(Tenant::getDeleted, 0)
                .last("LIMIT 1"));
        return tenant == null ? null : toSimpleVO(tenant);
    }

    private Tenant requireTenant(Long tenantId) {
        Tenant tenant = tenantMapper.selectById(tenantId);
        if (tenant == null || tenant.getDeleted() == 1) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "租户不存在");
        }
        return tenant;
    }

    private TenantVO toVO(Tenant tenant) {
        TenantVO vo = new TenantVO();
        vo.setId(tenant.getId());
        vo.setTenantCode(tenant.getTenantCode());
        vo.setTenantName(tenant.getTenantName());
        vo.setContactName(tenant.getContactName());
        vo.setContactPhone(tenant.getContactPhone());
        vo.setContactEmail(tenant.getContactEmail());
        vo.setStatus(tenant.getStatus());
        vo.setCreditStatus(tenant.getCreditStatus());
        vo.setDefaultDailyQuota(tenant.getDefaultDailyQuota());
        vo.setCreatedAt(DateTimeUtils.format(tenant.getCreatedAt()));
        return vo;
    }

    private TenantSimpleVO toSimpleVO(Tenant tenant) {
        TenantSimpleVO vo = new TenantSimpleVO();
        vo.setId(tenant.getId());
        vo.setTenantCode(tenant.getTenantCode());
        vo.setTenantName(tenant.getTenantName());
        return vo;
    }
}
