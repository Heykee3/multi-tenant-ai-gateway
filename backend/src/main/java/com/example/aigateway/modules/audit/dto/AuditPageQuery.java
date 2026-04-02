package com.example.aigateway.modules.audit.dto;

import com.example.aigateway.common.response.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AuditPageQuery extends PageQuery {

    private String moduleName;
    private String actionName;
    private String operatorUsername;
}
