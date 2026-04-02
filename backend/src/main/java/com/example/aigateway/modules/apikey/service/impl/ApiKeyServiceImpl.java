package com.example.aigateway.modules.apikey.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.util.CodeGenerator;
import com.example.aigateway.common.util.DateTimeUtils;
import com.example.aigateway.modules.apikey.dto.ApiKeyCreateRequest;
import com.example.aigateway.modules.apikey.dto.ApiKeyPageQuery;
import com.example.aigateway.modules.apikey.entity.ApiKey;
import com.example.aigateway.modules.apikey.mapper.ApiKeyMapper;
import com.example.aigateway.modules.apikey.service.ApiKeyService;
import com.example.aigateway.modules.apikey.vo.ApiKeySecretVO;
import com.example.aigateway.modules.apikey.vo.ApiKeyVO;
import com.example.aigateway.modules.app.entity.AppClient;
import com.example.aigateway.modules.app.mapper.AppClientMapper;
import com.example.aigateway.modules.app.service.AppService;
import com.example.aigateway.modules.audit.service.AuditService;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ApiKeyServiceImpl implements ApiKeyService {

    private final ApiKeyMapper apiKeyMapper;
    private final AppClientMapper appClientMapper;
    private final AppService appService;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    @Override
    public PageResponse<ApiKeyVO> page(Long tenantId, ApiKeyPageQuery query) {
        LambdaQueryWrapper<ApiKey> wrapper = new LambdaQueryWrapper<ApiKey>()
                .eq(ApiKey::getTenantId, tenantId)
                .eq(ApiKey::getDeleted, 0)
                .eq(query.getAppId() != null, ApiKey::getAppId, query.getAppId())
                .eq(query.getStatus() != null, ApiKey::getStatus, query.getStatus())
                .orderByDesc(ApiKey::getCreatedAt);
        Page<ApiKey> page = apiKeyMapper.selectPage(query.toPage(), wrapper);
        Map<Long, String> appNames = appClientMapper.selectBatchIds(page.getRecords().stream().map(ApiKey::getAppId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(AppClient::getId, AppClient::getAppName, (a, b) -> a));
        return PageResponse.<ApiKeyVO>builder()
                .records(page.getRecords().stream().map(item -> toVO(item, appNames.get(item.getAppId()))).toList())
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiKeySecretVO create(Long tenantId, Long operatorId, ApiKeyCreateRequest request) {
        appService.requireTenantApp(tenantId, request.getAppId());
        String secret = CodeGenerator.generateSecret();
        String keyPrefix = secret.substring(0, Math.min(secret.length(), 20));
        ApiKey apiKey = new ApiKey();
        apiKey.setTenantId(tenantId);
        apiKey.setAppId(request.getAppId());
        apiKey.setKeyPrefix(keyPrefix);
        apiKey.setSecretHash(passwordEncoder.encode(secret));
        apiKey.setKeyName(request.getKeyName());
        apiKey.setStatus(1);
        apiKey.setRateLimitQps(request.getRateLimitQps());
        apiKey.setDailyQuota(request.getDailyQuota());
        apiKey.setExpiredAt(DateTimeUtils.parseDateTime(request.getExpiredAt()));
        apiKey.setCreatedBy(operatorId);
        apiKey.setUpdatedBy(operatorId);
        apiKey.setDeleted(0);
        apiKeyMapper.insert(apiKey);

        ApiKeySecretVO vo = new ApiKeySecretVO();
        vo.setId(apiKey.getId());
        vo.setKeyPrefix(keyPrefix);
        vo.setSecret(secret);
        vo.setExpiredAt(DateTimeUtils.format(apiKey.getExpiredAt()));
        auditService.record(tenantId, operatorId, null, "API_KEY", "CREATE", "apiKey", String.valueOf(apiKey.getId()), true, null, request, vo);
        return vo;
    }

    @Override
    public void updateStatus(Long tenantId, Long operatorId, Long id, Integer status) {
        ApiKey apiKey = requireTenantApiKey(tenantId, id);
        apiKey.setStatus(status);
        apiKey.setUpdatedBy(operatorId);
        apiKeyMapper.updateById(apiKey);
        auditService.record(tenantId, operatorId, null, "API_KEY", "UPDATE_STATUS", "apiKey", String.valueOf(id), true, null, status, null);
    }

    @Override
    public void delete(Long tenantId, Long operatorId, Long id) {
        ApiKey apiKey = requireTenantApiKey(tenantId, id);
        apiKey.setDeleted(1);
        apiKey.setUpdatedBy(operatorId);
        apiKeyMapper.updateById(apiKey);
        auditService.record(tenantId, operatorId, null, "API_KEY", "DELETE", "apiKey", String.valueOf(id), true, null, null, null);
    }

    @Override
    public ApiKey requireTenantApiKey(Long tenantId, Long apiKeyId) {
        ApiKey apiKey = apiKeyMapper.selectById(apiKeyId);
        if (apiKey == null || apiKey.getDeleted() == 1 || !tenantId.equals(apiKey.getTenantId())) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "API Key不存在");
        }
        return apiKey;
    }

    @Override
    public ApiKey findByPrefix(String keyPrefix) {
        return apiKeyMapper.selectOne(new LambdaQueryWrapper<ApiKey>()
                .eq(ApiKey::getKeyPrefix, keyPrefix)
                .eq(ApiKey::getDeleted, 0)
                .last("LIMIT 1"));
    }

    @Override
    public void touchLastUsed(Long apiKeyId) {
        ApiKey apiKey = apiKeyMapper.selectById(apiKeyId);
        if (apiKey != null) {
            apiKey.setLastUsedAt(LocalDateTime.now());
            apiKeyMapper.updateById(apiKey);
        }
    }

    private ApiKeyVO toVO(ApiKey entity, String appName) {
        ApiKeyVO vo = new ApiKeyVO();
        vo.setId(entity.getId());
        vo.setAppId(entity.getAppId());
        vo.setAppName(appName);
        vo.setKeyName(entity.getKeyName());
        vo.setKeyPrefix(entity.getKeyPrefix());
        vo.setStatus(entity.getStatus());
        vo.setRateLimitQps(entity.getRateLimitQps());
        vo.setDailyQuota(entity.getDailyQuota());
        vo.setExpiredAt(DateTimeUtils.format(entity.getExpiredAt()));
        vo.setLastUsedAt(DateTimeUtils.format(entity.getLastUsedAt()));
        vo.setCreatedAt(DateTimeUtils.format(entity.getCreatedAt()));
        return vo;
    }
}
