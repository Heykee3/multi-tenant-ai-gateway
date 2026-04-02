package com.example.aigateway.modules.tenant.service;

import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.modules.tenant.dto.TenantCreateRequest;
import com.example.aigateway.modules.tenant.dto.TenantPageQuery;
import com.example.aigateway.modules.tenant.vo.TenantSimpleVO;
import com.example.aigateway.modules.tenant.vo.TenantVO;

public interface TenantService {

    PageResponse<TenantVO> page(TenantPageQuery query);

    TenantVO create(TenantCreateRequest request, Long operatorId);

    void updateStatus(Long id, Integer status, Long operatorId);

    TenantSimpleVO getSimpleById(Long tenantId);

    TenantSimpleVO getSimpleByCode(String tenantCode);
}
