package com.example.aigateway.modules.app.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("app_client")
public class AppClient {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String appCode;
    private String appName;
    private String appDesc;
    private Integer status;
    private Integer rateLimitQps;
    private Long dailyQuota;
    private String callbackUrl;
    private String ipWhitelist;
    private Long createdBy;
    private Long updatedBy;
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
