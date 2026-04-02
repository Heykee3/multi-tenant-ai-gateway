package com.example.aigateway.modules.audit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aigateway.common.context.RequestContextHolder;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.util.DateTimeUtils;
import com.example.aigateway.common.util.JsonUtils;
import com.example.aigateway.modules.audit.dto.AuditPageQuery;
import com.example.aigateway.modules.audit.entity.AuditLog;
import com.example.aigateway.modules.audit.mapper.AuditLogMapper;
import com.example.aigateway.modules.audit.service.AuditService;
import com.example.aigateway.modules.audit.vo.AuditVO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogMapper auditLogMapper;

    @Override
    public void record(Long tenantId, Long userId, String username, String moduleName, String actionName,
                       String targetType, String targetId, boolean success, String errorMessage, Object requestBody, Object responseBody) {
        AuditLog auditLog = new AuditLog();
        auditLog.setTenantId(tenantId);
        auditLog.setOperatorUserId(userId);
        auditLog.setOperatorUsername(username);
        auditLog.setModuleName(moduleName);
        auditLog.setActionName(actionName);
        auditLog.setTargetType(targetType);
        auditLog.setTargetId(targetId);
        auditLog.setRequestId(RequestContextHolder.getRequestId());
        auditLog.setTraceId(RequestContextHolder.getTraceId());
        auditLog.setOperationResult(success ? 1 : 0);
        auditLog.setErrorMessage(errorMessage);
        auditLog.setRequestBody(JsonUtils.toJson(requestBody));
        auditLog.setResponseBody(JsonUtils.toJson(responseBody));
        auditLogMapper.insert(auditLog);
    }

    @Override
    public PageResponse<AuditVO> pagePlatform(AuditPageQuery query) {
        return pageInternal(null, query);
    }

    @Override
    public PageResponse<AuditVO> pageTenant(Long tenantId, AuditPageQuery query) {
        return pageInternal(tenantId, query);
    }

    private PageResponse<AuditVO> pageInternal(Long tenantId, AuditPageQuery query) {
        LambdaQueryWrapper<AuditLog> wrapper = new LambdaQueryWrapper<>();
        if (tenantId != null) {
            wrapper.eq(AuditLog::getTenantId, tenantId);
        }
        wrapper.like(StringUtils.isNotBlank(query.getModuleName()), AuditLog::getModuleName, query.getModuleName())
                .like(StringUtils.isNotBlank(query.getActionName()), AuditLog::getActionName, query.getActionName())
                .like(StringUtils.isNotBlank(query.getOperatorUsername()), AuditLog::getOperatorUsername, query.getOperatorUsername())
                .orderByDesc(AuditLog::getCreatedAt);
        Page<AuditLog> page = auditLogMapper.selectPage(query.toPage(), wrapper);
        List<AuditVO> records = page.getRecords().stream().map(this::toVO).toList();
        return PageResponse.<AuditVO>builder()
                .records(records)
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    private AuditVO toVO(AuditLog entity) {
        AuditVO vo = new AuditVO();
        vo.setId(entity.getId());
        vo.setModuleName(entity.getModuleName());
        vo.setActionName(entity.getActionName());
        vo.setOperatorUsername(entity.getOperatorUsername());
        vo.setTargetType(entity.getTargetType());
        vo.setTargetId(entity.getTargetId());
        vo.setOperationResult(entity.getOperationResult());
        vo.setErrorMessage(entity.getErrorMessage());
        vo.setCreatedAt(DateTimeUtils.format(entity.getCreatedAt()));
        return vo;
    }
}
