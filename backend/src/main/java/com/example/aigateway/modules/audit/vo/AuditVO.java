package com.example.aigateway.modules.audit.vo;

import lombok.Data;

@Data
public class AuditVO {

    private Long id;
    private String moduleName;
    private String actionName;
    private String operatorUsername;
    private String targetType;
    private String targetId;
    private Integer operationResult;
    private String errorMessage;
    private String createdAt;
}
