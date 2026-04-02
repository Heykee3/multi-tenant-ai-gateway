package com.example.aigateway.modules.audit.service;

import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.modules.audit.dto.AuditPageQuery;
import com.example.aigateway.modules.audit.vo.AuditVO;

public interface AuditService {

    void record(Long tenantId, Long userId, String username, String moduleName, String actionName,
                String targetType, String targetId, boolean success, String errorMessage, Object requestBody, Object responseBody);

    PageResponse<AuditVO> pagePlatform(AuditPageQuery query);

    PageResponse<AuditVO> pageTenant(Long tenantId, AuditPageQuery query);
}
