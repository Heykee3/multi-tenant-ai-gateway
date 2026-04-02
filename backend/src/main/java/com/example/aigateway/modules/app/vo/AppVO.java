package com.example.aigateway.modules.app.vo;

import java.util.List;
import lombok.Data;

@Data
public class AppVO {

    private Long id;
    private String appCode;
    private String appName;
    private String appDesc;
    private Integer status;
    private Integer rateLimitQps;
    private Long dailyQuota;
    private String callbackUrl;
    private List<String> ipWhitelist;
    private String createdAt;
}
