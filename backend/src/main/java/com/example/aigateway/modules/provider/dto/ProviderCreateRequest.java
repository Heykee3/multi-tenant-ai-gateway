package com.example.aigateway.modules.provider.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProviderCreateRequest {

    @NotBlank(message = "providerCode不能为空")
    private String providerCode;

    @NotBlank(message = "providerName不能为空")
    private String providerName;

    @NotNull(message = "providerType不能为空")
    private Integer providerType;

    @NotBlank(message = "baseUrl不能为空")
    private String baseUrl;

    private String apiKey;
    private Integer timeoutMs;
    private Boolean enabled;
    private String remark;
}
