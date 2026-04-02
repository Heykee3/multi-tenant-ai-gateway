package com.example.aigateway.modules.provider.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.util.DateTimeUtils;
import com.example.aigateway.modules.audit.service.AuditService;
import com.example.aigateway.modules.provider.dto.ModelCreateRequest;
import com.example.aigateway.modules.provider.dto.ModelPageQuery;
import com.example.aigateway.modules.provider.dto.ProviderCreateRequest;
import com.example.aigateway.modules.provider.dto.ProviderPageQuery;
import com.example.aigateway.modules.provider.entity.ModelDefinition;
import com.example.aigateway.modules.provider.entity.ModelProvider;
import com.example.aigateway.modules.provider.mapper.ModelDefinitionMapper;
import com.example.aigateway.modules.provider.mapper.ModelProviderMapper;
import com.example.aigateway.modules.provider.service.ProviderService;
import com.example.aigateway.modules.provider.vo.ModelVO;
import com.example.aigateway.modules.provider.vo.ProviderVO;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProviderServiceImpl implements ProviderService {

    private final ModelProviderMapper modelProviderMapper;
    private final ModelDefinitionMapper modelDefinitionMapper;
    private final AuditService auditService;

    @Override
    public PageResponse<ProviderVO> pageProviders(ProviderPageQuery query) {
        LambdaQueryWrapper<ModelProvider> wrapper = new LambdaQueryWrapper<ModelProvider>()
                .eq(ModelProvider::getDeleted, 0)
                .like(StringUtils.isNotBlank(query.getProviderName()), ModelProvider::getProviderName, query.getProviderName())
                .eq(query.getEnabled() != null, ModelProvider::getEnabled, query.getEnabled())
                .orderByDesc(ModelProvider::getCreatedAt);
        Page<ModelProvider> page = modelProviderMapper.selectPage(query.toPage(), wrapper);
        return PageResponse.<ProviderVO>builder()
                .records(page.getRecords().stream().map(this::toProviderVO).toList())
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProviderVO createProvider(ProviderCreateRequest request, Long operatorId) {
        long count = modelProviderMapper.selectCount(new LambdaQueryWrapper<ModelProvider>()
                .eq(ModelProvider::getProviderCode, request.getProviderCode())
                .eq(ModelProvider::getDeleted, 0));
        if (count > 0) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "providerCode已存在");
        }
        ModelProvider provider = new ModelProvider();
        provider.setProviderCode(request.getProviderCode());
        provider.setProviderName(request.getProviderName());
        provider.setProviderType(request.getProviderType());
        provider.setBaseUrl(request.getBaseUrl());
        provider.setApiKeyEncrypted(StringUtils.isBlank(request.getApiKey())
                ? null
                : Base64.getEncoder().encodeToString(request.getApiKey().getBytes(StandardCharsets.UTF_8)));
        provider.setEnabled(Boolean.TRUE.equals(request.getEnabled()) ? 1 : 0);
        provider.setHealthStatus(1);
        provider.setTimeoutMs(request.getTimeoutMs() == null ? 30000 : request.getTimeoutMs());
        provider.setRemark(request.getRemark());
        provider.setDeleted(0);
        provider.setCreatedBy(operatorId);
        provider.setUpdatedBy(operatorId);
        modelProviderMapper.insert(provider);
        ProviderVO vo = toProviderVO(provider);
        auditService.record(null, operatorId, null, "PROVIDER", "CREATE", "provider", String.valueOf(provider.getId()), true, null, request, vo);
        return vo;
    }

    @Override
    public PageResponse<ModelVO> pageModels(ModelPageQuery query) {
        LambdaQueryWrapper<ModelDefinition> wrapper = new LambdaQueryWrapper<ModelDefinition>()
                .eq(ModelDefinition::getDeleted, 0)
                .eq(query.getProviderId() != null, ModelDefinition::getProviderId, query.getProviderId())
                .eq(query.getModelType() != null, ModelDefinition::getModelType, query.getModelType())
                .eq(query.getEnabled() != null, ModelDefinition::getEnabled, query.getEnabled())
                .orderByDesc(ModelDefinition::getCreatedAt);
        Page<ModelDefinition> page = modelDefinitionMapper.selectPage(query.toPage(), wrapper);
        Map<Long, String> providerNames = modelProviderMapper.selectList(new LambdaQueryWrapper<ModelProvider>()
                        .eq(ModelProvider::getDeleted, 0))
                .stream()
                .collect(Collectors.toMap(ModelProvider::getId, ModelProvider::getProviderName, (a, b) -> a));
        List<ModelVO> records = page.getRecords().stream().map(item -> toModelVO(item, providerNames.get(item.getProviderId()))).toList();
        return PageResponse.<ModelVO>builder()
                .records(records)
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ModelVO createModel(ModelCreateRequest request, Long operatorId) {
        requireProvider(request.getProviderId());
        long count = modelDefinitionMapper.selectCount(new LambdaQueryWrapper<ModelDefinition>()
                .eq(ModelDefinition::getProviderId, request.getProviderId())
                .eq(ModelDefinition::getModelCode, request.getModelCode())
                .eq(ModelDefinition::getDeleted, 0));
        if (count > 0) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "modelCode已存在");
        }
        ModelDefinition model = new ModelDefinition();
        model.setProviderId(request.getProviderId());
        model.setModelCode(request.getModelCode());
        model.setModelName(request.getModelName());
        model.setModelType(request.getModelType());
        model.setContextWindow(request.getContextWindow());
        model.setMaxOutputTokens(request.getMaxOutputTokens());
        model.setEnabled(Boolean.TRUE.equals(request.getEnabled()) ? 1 : 0);
        model.setRemark(request.getRemark());
        model.setDeleted(0);
        model.setCreatedBy(operatorId);
        model.setUpdatedBy(operatorId);
        modelDefinitionMapper.insert(model);
        ModelProvider provider = requireProvider(model.getProviderId());
        ModelVO vo = toModelVO(model, provider.getProviderName());
        auditService.record(null, operatorId, null, "MODEL", "CREATE", "model", String.valueOf(model.getId()), true, null, request, vo);
        return vo;
    }

    @Override
    public ModelProvider requireProvider(Long providerId) {
        ModelProvider provider = modelProviderMapper.selectById(providerId);
        if (provider == null || provider.getDeleted() == 1) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "模型提供方不存在");
        }
        return provider;
    }

    @Override
    public ModelDefinition findEnabledModel(Long providerId, String modelCode) {
        return modelDefinitionMapper.selectOne(new LambdaQueryWrapper<ModelDefinition>()
                .eq(ModelDefinition::getProviderId, providerId)
                .eq(ModelDefinition::getModelCode, modelCode)
                .eq(ModelDefinition::getDeleted, 0)
                .eq(ModelDefinition::getEnabled, 1)
                .last("LIMIT 1"));
    }

    private ProviderVO toProviderVO(ModelProvider provider) {
        ProviderVO vo = new ProviderVO();
        vo.setId(provider.getId());
        vo.setProviderCode(provider.getProviderCode());
        vo.setProviderName(provider.getProviderName());
        vo.setProviderType(provider.getProviderType());
        vo.setBaseUrl(provider.getBaseUrl());
        vo.setEnabled(provider.getEnabled() == 1);
        vo.setHealthStatus(provider.getHealthStatus());
        vo.setTimeoutMs(provider.getTimeoutMs());
        vo.setRemark(provider.getRemark());
        vo.setCreatedAt(DateTimeUtils.format(provider.getCreatedAt()));
        return vo;
    }

    private ModelVO toModelVO(ModelDefinition model, String providerName) {
        ModelVO vo = new ModelVO();
        vo.setId(model.getId());
        vo.setProviderId(model.getProviderId());
        vo.setProviderName(providerName);
        vo.setModelCode(model.getModelCode());
        vo.setModelName(model.getModelName());
        vo.setModelType(model.getModelType());
        vo.setContextWindow(model.getContextWindow());
        vo.setMaxOutputTokens(model.getMaxOutputTokens());
        vo.setEnabled(model.getEnabled() == 1);
        return vo;
    }
}
