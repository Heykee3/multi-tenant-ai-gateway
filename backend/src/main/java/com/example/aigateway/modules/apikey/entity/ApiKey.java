package com.example.aigateway.modules.apikey.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("api_key")
public class ApiKey {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private Long appId;
    private String keyPrefix;
    private String secretHash;
    private String keyName;
    private Integer status;
    private Integer rateLimitQps;
    private Long dailyQuota;
    private LocalDateTime expiredAt;
    private LocalDateTime lastUsedAt;
    private Long createdBy;
    private Long updatedBy;
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
