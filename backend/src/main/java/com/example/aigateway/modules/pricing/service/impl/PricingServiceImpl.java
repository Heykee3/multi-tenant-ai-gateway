package com.example.aigateway.modules.pricing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.util.DateTimeUtils;
import com.example.aigateway.modules.audit.service.AuditService;
import com.example.aigateway.modules.pricing.dto.PricingCreateRequest;
import com.example.aigateway.modules.pricing.dto.PricingPageQuery;
import com.example.aigateway.modules.pricing.entity.ModelPricing;
import com.example.aigateway.modules.pricing.mapper.ModelPricingMapper;
import com.example.aigateway.modules.pricing.service.PricingService;
import com.example.aigateway.modules.pricing.vo.PricingVO;
import com.example.aigateway.modules.provider.entity.ModelProvider;
import com.example.aigateway.modules.provider.mapper.ModelProviderMapper;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PricingServiceImpl implements PricingService {

    private final ModelPricingMapper modelPricingMapper;
    private final ModelProviderMapper modelProviderMapper;
    private final AuditService auditService;

    @Override
    public PageResponse<PricingVO> page(PricingPageQuery query) {
        LambdaQueryWrapper<ModelPricing> wrapper = new LambdaQueryWrapper<ModelPricing>()
                .eq(query.getProviderId() != null, ModelPricing::getProviderId, query.getProviderId())
                .eq(query.getEnabled() != null, ModelPricing::getEnabled, query.getEnabled())
                .eq(query.getModelCode() != null && !query.getModelCode().isBlank(), ModelPricing::getModelCode, query.getModelCode())
                .orderByDesc(ModelPricing::getCreatedAt);
        Page<ModelPricing> page = modelPricingMapper.selectPage(query.toPage(), wrapper);
        Map<Long, String> providerNames = modelProviderMapper.selectList(null).stream()
                .collect(Collectors.toMap(ModelProvider::getId, ModelProvider::getProviderName, (a, b) -> a));
        return PageResponse.<PricingVO>builder()
                .records(page.getRecords().stream().map(item -> toVO(item, providerNames.get(item.getProviderId()))).toList())
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PricingVO create(PricingCreateRequest request, Long operatorId) {
        ModelProvider provider = modelProviderMapper.selectById(request.getProviderId());
        if (provider == null || provider.getDeleted() == 1) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "provider不存在");
        }
        ModelPricing pricing = new ModelPricing();
        pricing.setProviderId(request.getProviderId());
        pricing.setModelCode(request.getModelCode());
        pricing.setBillingType(request.getBillingType());
        pricing.setCurrency(request.getCurrency());
        pricing.setInputPricePer1k(request.getInputPricePer1k() == null ? java.math.BigDecimal.ZERO : request.getInputPricePer1k());
        pricing.setOutputPricePer1k(request.getOutputPricePer1k() == null ? java.math.BigDecimal.ZERO : request.getOutputPricePer1k());
        pricing.setRequestPrice(request.getRequestPrice() == null ? java.math.BigDecimal.ZERO : request.getRequestPrice());
        pricing.setFilePrice(request.getFilePrice() == null ? java.math.BigDecimal.ZERO : request.getFilePrice());
        pricing.setEffectiveFrom(request.getEffectiveFrom() == null ? LocalDateTime.now() : DateTimeUtils.parseDateTime(request.getEffectiveFrom()));
        pricing.setEffectiveTo(DateTimeUtils.parseDateTime(request.getEffectiveTo()));
        pricing.setEnabled(1);
        pricing.setCreatedBy(operatorId);
        pricing.setUpdatedBy(operatorId);
        modelPricingMapper.insert(pricing);
        PricingVO vo = toVO(pricing, provider.getProviderName());
        auditService.record(null, operatorId, null, "PRICING", "CREATE", "pricing", String.valueOf(pricing.getId()), true, null, request, vo);
        return vo;
    }

    @Override
    public ModelPricing findEffectivePricing(Long providerId, String modelCode) {
        return modelPricingMapper.selectOne(new LambdaQueryWrapper<ModelPricing>()
                .eq(ModelPricing::getProviderId, providerId)
                .eq(ModelPricing::getModelCode, modelCode)
                .eq(ModelPricing::getEnabled, 1)
                .orderByDesc(ModelPricing::getEffectiveFrom)
                .last("LIMIT 1"));
    }

    private PricingVO toVO(ModelPricing entity, String providerName) {
        PricingVO vo = new PricingVO();
        vo.setId(entity.getId());
        vo.setProviderId(entity.getProviderId());
        vo.setProviderName(providerName);
        vo.setModelCode(entity.getModelCode());
        vo.setBillingType(entity.getBillingType());
        vo.setCurrency(entity.getCurrency());
        vo.setInputPricePer1k(entity.getInputPricePer1k());
        vo.setOutputPricePer1k(entity.getOutputPricePer1k());
        vo.setRequestPrice(entity.getRequestPrice());
        vo.setFilePrice(entity.getFilePrice());
        vo.setEffectiveFrom(DateTimeUtils.format(entity.getEffectiveFrom()));
        vo.setEffectiveTo(DateTimeUtils.format(entity.getEffectiveTo()));
        vo.setEnabled(entity.getEnabled() == 1);
        return vo;
    }
}
