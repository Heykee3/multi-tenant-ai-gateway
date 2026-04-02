package com.example.aigateway.modules.provider.service;

import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.modules.provider.dto.ModelCreateRequest;
import com.example.aigateway.modules.provider.dto.ModelPageQuery;
import com.example.aigateway.modules.provider.dto.ProviderCreateRequest;
import com.example.aigateway.modules.provider.dto.ProviderPageQuery;
import com.example.aigateway.modules.provider.entity.ModelDefinition;
import com.example.aigateway.modules.provider.entity.ModelProvider;
import com.example.aigateway.modules.provider.vo.ModelVO;
import com.example.aigateway.modules.provider.vo.ProviderVO;

public interface ProviderService {

    PageResponse<ProviderVO> pageProviders(ProviderPageQuery query);

    ProviderVO createProvider(ProviderCreateRequest request, Long operatorId);

    PageResponse<ModelVO> pageModels(ModelPageQuery query);

    ModelVO createModel(ModelCreateRequest request, Long operatorId);

    ModelProvider requireProvider(Long providerId);

    ModelDefinition findEnabledModel(Long providerId, String modelCode);
}
