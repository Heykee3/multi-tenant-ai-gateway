package com.example.aigateway.modules.user.dto;

import com.example.aigateway.common.response.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class TenantUserPageQuery extends PageQuery {

    private String keyword;
    private Integer status;
}
