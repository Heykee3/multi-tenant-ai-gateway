package com.example.aigateway.modules.apikey.service;

import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.modules.apikey.dto.ApiKeyCreateRequest;
import com.example.aigateway.modules.apikey.dto.ApiKeyPageQuery;
import com.example.aigateway.modules.apikey.entity.ApiKey;
import com.example.aigateway.modules.apikey.vo.ApiKeySecretVO;
import com.example.aigateway.modules.apikey.vo.ApiKeyVO;

public interface ApiKeyService {

    PageResponse<ApiKeyVO> page(Long tenantId, ApiKeyPageQuery query);

    ApiKeySecretVO create(Long tenantId, Long operatorId, ApiKeyCreateRequest request);

    void updateStatus(Long tenantId, Long operatorId, Long id, Integer status);

    void delete(Long tenantId, Long operatorId, Long id);

    ApiKey requireTenantApiKey(Long tenantId, Long apiKeyId);

    ApiKey findByPrefix(String keyPrefix);

    void touchLastUsed(Long apiKeyId);
}
