package com.example.aigateway.modules.tenant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TenantCreateRequest {

    @NotBlank(message = "tenantCode不能为空")
    private String tenantCode;

    @NotBlank(message = "tenantName不能为空")
    private String tenantName;

    private String contactName;
    private String contactPhone;
    private String contactEmail;

    @NotNull(message = "defaultDailyQuota不能为空")
    private Long defaultDailyQuota;

    private String remark;
}
