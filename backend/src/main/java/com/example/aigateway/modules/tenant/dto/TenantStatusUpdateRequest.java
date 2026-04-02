package com.example.aigateway.modules.tenant.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TenantStatusUpdateRequest {

    @NotNull(message = "status不能为空")
    private Integer status;
}
