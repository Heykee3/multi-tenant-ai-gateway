package com.example.aigateway.modules.provider.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ModelCreateRequest {

    @NotNull(message = "providerId不能为空")
    private Long providerId;

    @NotBlank(message = "modelCode不能为空")
    private String modelCode;

    @NotBlank(message = "modelName不能为空")
    private String modelName;

    @NotNull(message = "modelType不能为空")
    private Integer modelType;

    private Integer contextWindow;
    private Integer maxOutputTokens;
    private Boolean enabled;
    private String remark;
}
