package com.example.aigateway.modules.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AppModelBindingItemDTO {

    @NotNull(message = "providerId不能为空")
    private Long providerId;

    @NotBlank(message = "modelCode不能为空")
    private String modelCode;

    @NotNull(message = "priority不能为空")
    private Integer priority;

    @NotNull(message = "enabled不能为空")
    private Boolean enabled;
}
