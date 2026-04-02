package com.example.aigateway.modules.app.dto;

import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AppUpdateRequest {

    @NotBlank(message = "appName不能为空")
    private String appName;
    private String appDesc;
    @NotNull(message = "rateLimitQps不能为空")
    private Integer rateLimitQps;
    @NotNull(message = "dailyQuota不能为空")
    private Long dailyQuota;
    private String callbackUrl;
    private List<String> ipWhitelist;
    @NotNull(message = "status不能为空")
    private Integer status;
}
