package com.example.aigateway.modules.user.service;

import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.modules.user.dto.TenantUserCreateRequest;
import com.example.aigateway.modules.user.dto.TenantUserPageQuery;
import com.example.aigateway.modules.user.vo.TenantUserVO;

public interface TenantUserService {

    PageResponse<TenantUserVO> page(Long tenantId, TenantUserPageQuery query);

    TenantUserVO create(Long tenantId, Long operatorId, TenantUserCreateRequest request);
}
