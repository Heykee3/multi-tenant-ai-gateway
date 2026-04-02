package com.example.aigateway.modules.openapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aigateway.common.constant.SecurityConstants;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import com.example.aigateway.common.security.OpenApiPrincipal;
import com.example.aigateway.infrastructure.redis.RedisRateLimitService;
import com.example.aigateway.modules.apikey.entity.ApiKey;
import com.example.aigateway.modules.apikey.service.ApiKeyService;
import com.example.aigateway.modules.app.entity.AppClient;
import com.example.aigateway.modules.app.mapper.AppClientMapper;
import com.example.aigateway.modules.billing.service.BillingService;
import com.example.aigateway.modules.openapi.service.ApiKeyAuthService;
import com.example.aigateway.modules.tenant.entity.Tenant;
import com.example.aigateway.modules.tenant.mapper.TenantMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApiKeyAuthServiceImpl implements ApiKeyAuthService {

    private final ApiKeyService apiKeyService;
    private final AppClientMapper appClientMapper;
    private final TenantMapper tenantMapper;
    private final BillingService billingService;
    private final RedisRateLimitService redisRateLimitService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public OpenApiPrincipal authenticate(String secret, HttpServletRequest request) {
        if (secret == null || !secret.startsWith(SecurityConstants.API_KEY_PREFIX)) {
            throw new BusinessException(ErrorCodeEnum.API_KEY_INVALID);
        }
        String keyPrefix = secret.substring(0, Math.min(secret.length(), 20));
        ApiKey apiKey = apiKeyService.findByPrefix(keyPrefix);
        if (apiKey == null || !passwordEncoder.matches(secret, apiKey.getSecretHash())) {
            throw new BusinessException(ErrorCodeEnum.API_KEY_INVALID);
        }
        if (apiKey.getStatus() != 1 || (apiKey.getExpiredAt() != null && apiKey.getExpiredAt().isBefore(LocalDateTime.now()))) {
            throw new BusinessException(ErrorCodeEnum.API_KEY_DISABLED);
        }
        AppClient app = appClientMapper.selectById(apiKey.getAppId());
        if (app == null || app.getDeleted() == 1) {
            throw new BusinessException(ErrorCodeEnum.APP_DISABLED);
        }
        if (!apiKey.getTenantId().equals(app.getTenantId())) {
            throw new BusinessException(ErrorCodeEnum.API_KEY_INVALID);
        }
        if (app.getStatus() != 1) {
            throw new BusinessException(ErrorCodeEnum.APP_DISABLED);
        }
        Tenant tenant = tenantMapper.selectById(apiKey.getTenantId());
        if (tenant == null || tenant.getDeleted() == 1 || tenant.getStatus() != 1) {
            throw new BusinessException(ErrorCodeEnum.TENANT_DISABLED);
        }
        if (tenant.getCreditStatus() != null && tenant.getCreditStatus() == 2) {
            throw new BusinessException(ErrorCodeEnum.INSUFFICIENT_BALANCE);
        }
        if (billingService.requireBalance(tenant.getId()).getAvailableAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCodeEnum.INSUFFICIENT_BALANCE);
        }
        redisRateLimitService.checkQps("apiKey:" + apiKey.getId(), apiKey.getRateLimitQps());
        redisRateLimitService.checkQps("app:" + app.getId(), app.getRateLimitQps());
        redisRateLimitService.checkDailyQuota("apiKey:" + apiKey.getId(), apiKey.getDailyQuota());
        redisRateLimitService.checkDailyQuota("app:" + app.getId(), app.getDailyQuota());
        return OpenApiPrincipal.builder()
                .apiKeyId(apiKey.getId())
                .tenantId(apiKey.getTenantId())
                .appId(apiKey.getAppId())
                .keyPrefix(apiKey.getKeyPrefix())
                .appName(app.getAppName())
                .tenantCode(tenant.getTenantCode())
                .build();
    }
}
