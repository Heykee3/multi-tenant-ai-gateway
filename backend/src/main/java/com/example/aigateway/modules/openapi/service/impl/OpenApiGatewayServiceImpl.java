package com.example.aigateway.modules.openapi.service.impl;

import com.example.aigateway.common.context.RequestContextHolder;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import com.example.aigateway.common.security.OpenApiPrincipal;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.infrastructure.kafka.UsageEventMessage;
import com.example.aigateway.infrastructure.kafka.UsageEventPublisher;
import com.example.aigateway.infrastructure.redis.RedisRateLimitService;
import com.example.aigateway.modules.apikey.service.ApiKeyService;
import com.example.aigateway.modules.app.entity.AppModelBinding;
import com.example.aigateway.modules.app.service.AppService;
import com.example.aigateway.modules.file.service.FileService;
import com.example.aigateway.modules.openapi.dto.ChatCompletionRequest;
import com.example.aigateway.modules.openapi.dto.EmbeddingRequest;
import com.example.aigateway.modules.openapi.service.OpenAiCompatibleClient;
import com.example.aigateway.modules.openapi.service.OpenApiGatewayService;
import com.example.aigateway.modules.openapi.vo.OpenApiFileUploadResponseVO;
import com.example.aigateway.modules.pricing.entity.ModelPricing;
import com.example.aigateway.modules.pricing.service.PricingService;
import com.example.aigateway.modules.provider.entity.ModelProvider;
import com.example.aigateway.modules.provider.service.ProviderService;
import com.example.aigateway.modules.usage.entity.UsageEvent;
import com.example.aigateway.modules.usage.service.UsageService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class OpenApiGatewayServiceImpl implements OpenApiGatewayService {

    private final AppService appService;
    private final ProviderService providerService;
    private final PricingService pricingService;
    private final UsageService usageService;
    private final UsageEventPublisher usageEventPublisher;
    private final ApiKeyService apiKeyService;
    private final RedisRateLimitService redisRateLimitService;
    private final FileService fileService;
    private final OpenAiCompatibleClient openAiCompatibleClient;

    @Override
    public Map<String, Object> chat(ChatCompletionRequest request) {
        OpenApiPrincipal principal = SecurityUtils.currentOpenApiPrincipal();
        ResolvedRoute route = resolveRoute(principal.getAppId(), request.getModel());
        long start = System.currentTimeMillis();
        try {
            OpenAiCompatibleClient.ChatResult result = openAiCompatibleClient.chat(route.provider(), request);
            BigDecimal amount = calculateAmount(route.pricing(), result.promptTokens(), result.completionTokens(), BigDecimal.ZERO);
            UsageEvent event = buildUsageEvent(principal, route, "/openapi/v1/chat/completions",
                    1, null, null, result.promptTokens(), result.completionTokens(), (int) (System.currentTimeMillis() - start), amount);
            usageService.saveUsageEvent(event);
            postUsage(principal, event);
            apiKeyService.touchLastUsed(principal.getApiKeyId());
            return result.responseBody();
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            UsageEvent event = buildUsageEvent(principal, route, "/openapi/v1/chat/completions",
                    2, String.valueOf(ErrorCodeEnum.PROVIDER_CALL_FAILED.getCode()), exception.getMessage(),
                    0L, 0L, (int) (System.currentTimeMillis() - start), BigDecimal.ZERO);
            event.setBillingStatus(1);
            usageService.saveUsageEvent(event);
            throw new BusinessException(ErrorCodeEnum.PROVIDER_CALL_FAILED, exception.getMessage());
        }
    }

    @Override
    public Map<String, Object> embeddings(EmbeddingRequest request) {
        OpenApiPrincipal principal = SecurityUtils.currentOpenApiPrincipal();
        ResolvedRoute route = resolveRoute(principal.getAppId(), request.getModel());
        long start = System.currentTimeMillis();
        try {
            OpenAiCompatibleClient.EmbeddingResult result = openAiCompatibleClient.embeddings(route.provider(), request);
            BigDecimal amount = calculateAmount(route.pricing(), result.totalTokens(), 0L, BigDecimal.ZERO);
            UsageEvent event = buildUsageEvent(principal, route, "/openapi/v1/embeddings",
                    1, null, null, result.totalTokens(), 0L, (int) (System.currentTimeMillis() - start), amount);
            usageService.saveUsageEvent(event);
            postUsage(principal, event);
            apiKeyService.touchLastUsed(principal.getApiKeyId());
            return result.responseBody();
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            UsageEvent event = buildUsageEvent(principal, route, "/openapi/v1/embeddings",
                    2, String.valueOf(ErrorCodeEnum.PROVIDER_CALL_FAILED.getCode()), exception.getMessage(),
                    0L, 0L, (int) (System.currentTimeMillis() - start), BigDecimal.ZERO);
            event.setBillingStatus(1);
            usageService.saveUsageEvent(event);
            throw new BusinessException(ErrorCodeEnum.PROVIDER_CALL_FAILED, exception.getMessage());
        }
    }

    @Override
    public OpenApiFileUploadResponseVO uploadFile(String purpose, MultipartFile file) {
        OpenApiPrincipal principal = SecurityUtils.currentOpenApiPrincipal();
        ResolvedRoute route = resolveRoute(principal.getAppId(), null);
        long start = System.currentTimeMillis();
        try {
            OpenApiFileUploadResponseVO response = fileService.openApiUpload(principal.getTenantId(), principal.getAppId(), file);
            BigDecimal amount = calculateAmount(route.pricing(), 0L, 0L,
                    route.pricing() == null ? BigDecimal.ZERO : route.pricing().getFilePrice());
            UsageEvent event = buildUsageEvent(principal, route, "/openapi/v1/files",
                    1, null, null, 0L, 0L, (int) (System.currentTimeMillis() - start), amount);
            usageService.saveUsageEvent(event);
            postUsage(principal, event);
            apiKeyService.touchLastUsed(principal.getApiKeyId());
            return response;
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            UsageEvent event = buildUsageEvent(principal, route, "/openapi/v1/files",
                    2, String.valueOf(ErrorCodeEnum.SYSTEM_ERROR.getCode()), exception.getMessage(),
                    0L, 0L, (int) (System.currentTimeMillis() - start), BigDecimal.ZERO);
            event.setBillingStatus(1);
            usageService.saveUsageEvent(event);
            throw new BusinessException(ErrorCodeEnum.SYSTEM_ERROR, exception.getMessage());
        }
    }

    private ResolvedRoute resolveRoute(Long appId, String modelCode) {
        List<AppModelBinding> bindings = appService.listEnabledBindings(appId, modelCode);
        if (bindings.isEmpty()) {
            throw new BusinessException(ErrorCodeEnum.PROVIDER_CALL_FAILED, "未配置可用模型绑定");
        }
        AppModelBinding binding = bindings.get(0);
        ModelProvider provider = providerService.requireProvider(binding.getProviderId());
        ModelPricing pricing = pricingService.findEffectivePricing(binding.getProviderId(), binding.getModelCode());
        return new ResolvedRoute(binding, provider, pricing);
    }

    private UsageEvent buildUsageEvent(OpenApiPrincipal principal, ResolvedRoute route, String endpoint, int requestStatus,
                                       String errorCode, String errorMessage, long inputTokens, long outputTokens,
                                       int latencyMs, BigDecimal amount) {
        UsageEvent event = new UsageEvent();
        event.setTenantId(principal.getTenantId());
        event.setAppId(principal.getAppId());
        event.setApiKeyId(principal.getApiKeyId());
        event.setProviderId(route.provider().getId());
        event.setModelCode(route.binding().getModelCode());
        event.setRequestId(RequestContextHolder.getRequestId());
        event.setTraceId(RequestContextHolder.getTraceId());
        event.setEndpoint(endpoint);
        event.setRequestStatus(requestStatus);
        event.setErrorCode(errorCode);
        event.setErrorMessage(errorMessage);
        event.setInputTokens(inputTokens);
        event.setOutputTokens(outputTokens);
        event.setTotalTokens(inputTokens + outputTokens);
        event.setLatencyMs(latencyMs);
        event.setUnitPriceInput(route.pricing() == null ? BigDecimal.ZERO : route.pricing().getInputPricePer1k());
        event.setUnitPriceOutput(route.pricing() == null ? BigDecimal.ZERO : route.pricing().getOutputPricePer1k());
        event.setRequestPrice(route.pricing() == null ? BigDecimal.ZERO : route.pricing().getRequestPrice());
        event.setTotalAmount(amount);
        event.setBillingStatus(0);
        event.setOccurredAt(LocalDateTime.now());
        return event;
    }

    private BigDecimal calculateAmount(ModelPricing pricing, long inputTokens, long outputTokens, BigDecimal filePrice) {
        if (pricing == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal amount = BigDecimal.ZERO;
        if (pricing.getInputPricePer1k() != null) {
            amount = amount.add(pricing.getInputPricePer1k().multiply(BigDecimal.valueOf(inputTokens))
                    .divide(BigDecimal.valueOf(1000), 4, RoundingMode.HALF_UP));
        }
        if (pricing.getOutputPricePer1k() != null) {
            amount = amount.add(pricing.getOutputPricePer1k().multiply(BigDecimal.valueOf(outputTokens))
                    .divide(BigDecimal.valueOf(1000), 4, RoundingMode.HALF_UP));
        }
        if (pricing.getRequestPrice() != null) {
            amount = amount.add(pricing.getRequestPrice());
        }
        return amount.add(filePrice == null ? BigDecimal.ZERO : filePrice);
    }

    private void postUsage(OpenApiPrincipal principal, UsageEvent event) {
        usageEventPublisher.publish(new UsageEventMessage(event.getId()));
        redisRateLimitService.incrementDailyUsage("apiKey:" + principal.getApiKeyId());
        redisRateLimitService.incrementDailyUsage("app:" + principal.getAppId());
    }

    private record ResolvedRoute(AppModelBinding binding, ModelProvider provider, ModelPricing pricing) {
    }
}
