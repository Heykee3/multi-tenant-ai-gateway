package com.example.aigateway.modules.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.util.CodeGenerator;
import com.example.aigateway.common.util.DateTimeUtils;
import com.example.aigateway.common.util.JsonUtils;
import com.example.aigateway.modules.app.dto.AppCreateRequest;
import com.example.aigateway.modules.app.dto.AppModelBindingItemDTO;
import com.example.aigateway.modules.app.dto.AppModelBindingUpdateRequest;
import com.example.aigateway.modules.app.dto.AppPageQuery;
import com.example.aigateway.modules.app.dto.AppUpdateRequest;
import com.example.aigateway.modules.app.entity.AppClient;
import com.example.aigateway.modules.app.entity.AppModelBinding;
import com.example.aigateway.modules.app.mapper.AppClientMapper;
import com.example.aigateway.modules.app.mapper.AppModelBindingMapper;
import com.example.aigateway.modules.app.service.AppService;
import com.example.aigateway.modules.app.vo.AppDetailVO;
import com.example.aigateway.modules.app.vo.AppModelBindingVO;
import com.example.aigateway.modules.app.vo.AppVO;
import com.example.aigateway.modules.audit.service.AuditService;
import com.example.aigateway.modules.provider.entity.ModelProvider;
import com.example.aigateway.modules.provider.mapper.ModelProviderMapper;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AppServiceImpl implements AppService {

    private final AppClientMapper appClientMapper;
    private final AppModelBindingMapper appModelBindingMapper;
    private final ModelProviderMapper modelProviderMapper;
    private final AuditService auditService;

    @Override
    public PageResponse<AppVO> page(Long tenantId, AppPageQuery query) {
        LambdaQueryWrapper<AppClient> wrapper = new LambdaQueryWrapper<AppClient>()
                .eq(AppClient::getTenantId, tenantId)
                .eq(AppClient::getDeleted, 0)
                .like(StringUtils.isNotBlank(query.getAppName()), AppClient::getAppName, query.getAppName())
                .eq(query.getStatus() != null, AppClient::getStatus, query.getStatus())
                .orderByDesc(AppClient::getCreatedAt);
        Page<AppClient> page = appClientMapper.selectPage(query.toPage(), wrapper);
        return PageResponse.<AppVO>builder()
                .records(page.getRecords().stream().map(this::toVO).toList())
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppVO create(Long tenantId, Long operatorId, AppCreateRequest request) {
        AppClient app = new AppClient();
        app.setTenantId(tenantId);
        app.setAppCode(CodeGenerator.generateAppCode());
        app.setAppName(request.getAppName());
        app.setAppDesc(request.getAppDesc());
        app.setStatus(1);
        app.setRateLimitQps(request.getRateLimitQps());
        app.setDailyQuota(request.getDailyQuota());
        app.setCallbackUrl(request.getCallbackUrl());
        app.setIpWhitelist(JsonUtils.toJson(request.getIpWhitelist()));
        app.setDeleted(0);
        app.setCreatedBy(operatorId);
        app.setUpdatedBy(operatorId);
        appClientMapper.insert(app);
        AppVO vo = toVO(app);
        auditService.record(tenantId, operatorId, null, "APP", "CREATE", "app", String.valueOf(app.getId()), true, null, request, vo);
        return vo;
    }

    @Override
    public AppDetailVO detail(Long tenantId, Long appId) {
        AppClient app = requireTenantApp(tenantId, appId);
        List<AppModelBinding> bindings = appModelBindingMapper.selectList(new LambdaQueryWrapper<AppModelBinding>()
                .eq(AppModelBinding::getAppId, appId)
                .orderByAsc(AppModelBinding::getPriority));
        Map<Long, String> providerNames = modelProviderMapper.selectBatchIds(bindings.stream().map(AppModelBinding::getProviderId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(ModelProvider::getId, ModelProvider::getProviderName, (a, b) -> a));
        AppDetailVO vo = new AppDetailVO();
        vo.setAppInfo(toVO(app));
        vo.setBindings(bindings.stream().map(item -> {
            AppModelBindingVO bindingVO = new AppModelBindingVO();
            bindingVO.setProviderId(item.getProviderId());
            bindingVO.setProviderName(providerNames.get(item.getProviderId()));
            bindingVO.setModelCode(item.getModelCode());
            bindingVO.setPriority(item.getPriority());
            bindingVO.setEnabled(item.getEnabled() == 1);
            return bindingVO;
        }).toList());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppVO update(Long tenantId, Long operatorId, Long appId, AppUpdateRequest request) {
        AppClient app = requireTenantApp(tenantId, appId);
        app.setAppName(request.getAppName());
        app.setAppDesc(request.getAppDesc());
        app.setRateLimitQps(request.getRateLimitQps());
        app.setDailyQuota(request.getDailyQuota());
        app.setCallbackUrl(request.getCallbackUrl());
        app.setIpWhitelist(JsonUtils.toJson(request.getIpWhitelist()));
        app.setStatus(request.getStatus());
        app.setUpdatedBy(operatorId);
        appClientMapper.updateById(app);
        AppVO vo = toVO(app);
        auditService.record(tenantId, operatorId, null, "APP", "UPDATE", "app", String.valueOf(app.getId()), true, null, request, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBindings(Long tenantId, Long operatorId, Long appId, AppModelBindingUpdateRequest request) {
        requireTenantApp(tenantId, appId);
        appModelBindingMapper.delete(new LambdaQueryWrapper<AppModelBinding>().eq(AppModelBinding::getAppId, appId));
        for (AppModelBindingItemDTO item : request.getBindings()) {
            AppModelBinding binding = new AppModelBinding();
            binding.setTenantId(tenantId);
            binding.setAppId(appId);
            binding.setProviderId(item.getProviderId());
            binding.setModelCode(item.getModelCode());
            binding.setPriority(item.getPriority());
            binding.setEnabled(Boolean.TRUE.equals(item.getEnabled()) ? 1 : 0);
            binding.setCreatedBy(operatorId);
            binding.setUpdatedBy(operatorId);
            appModelBindingMapper.insert(binding);
        }
        auditService.record(tenantId, operatorId, null, "APP", "UPDATE_BINDING", "app", String.valueOf(appId), true, null, request, null);
    }

    @Override
    public AppClient requireTenantApp(Long tenantId, Long appId) {
        AppClient app = appClientMapper.selectById(appId);
        if (app == null || app.getDeleted() == 1 || !tenantId.equals(app.getTenantId())) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "应用不存在");
        }
        return app;
    }

    @Override
    public List<AppModelBinding> listEnabledBindings(Long appId, String modelCode) {
        return appModelBindingMapper.selectList(new LambdaQueryWrapper<AppModelBinding>()
                .eq(AppModelBinding::getAppId, appId)
                .eq(AppModelBinding::getEnabled, 1)
                .eq(StringUtils.isNotBlank(modelCode), AppModelBinding::getModelCode, modelCode)
                .orderByAsc(AppModelBinding::getPriority));
    }

    private AppVO toVO(AppClient app) {
        AppVO vo = new AppVO();
        vo.setId(app.getId());
        vo.setAppCode(app.getAppCode());
        vo.setAppName(app.getAppName());
        vo.setAppDesc(app.getAppDesc());
        vo.setStatus(app.getStatus());
        vo.setRateLimitQps(app.getRateLimitQps());
        vo.setDailyQuota(app.getDailyQuota());
        vo.setCallbackUrl(app.getCallbackUrl());
        vo.setIpWhitelist(JsonUtils.parseStringList(app.getIpWhitelist()));
        vo.setCreatedAt(DateTimeUtils.format(app.getCreatedAt()));
        return vo;
    }
}
