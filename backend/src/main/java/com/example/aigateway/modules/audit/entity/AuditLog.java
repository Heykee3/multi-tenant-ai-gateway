package com.example.aigateway.modules.audit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("audit_log")
public class AuditLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private Long operatorUserId;
    private String operatorUsername;
    private String moduleName;
    private String actionName;
    private String targetType;
    private String targetId;
    private String requestMethod;
    private String requestUri;
    private String requestId;
    private String traceId;
    private String clientIp;
    private Integer operationResult;
    private String errorMessage;
    private String requestBody;
    private String responseBody;
    private LocalDateTime createdAt;
}
