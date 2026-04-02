package com.example.aigateway.modules.apikey.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApiKeyStatusUpdateRequest {

    @NotNull(message = "status不能为空")
    private Integer status;
}
