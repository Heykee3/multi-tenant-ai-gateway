package com.example.aigateway.modules.tenant.vo;

import lombok.Data;

@Data
public class TenantVO {

    private Long id;
    private String tenantCode;
    private String tenantName;
    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private Integer status;
    private Integer creditStatus;
    private Long defaultDailyQuota;
    private String createdAt;
}
