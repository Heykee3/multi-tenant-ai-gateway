package com.example.aigateway.modules.tenant.dto;

import com.example.aigateway.common.response.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class TenantPageQuery extends PageQuery {

    private String tenantName;
    private Integer status;
}
