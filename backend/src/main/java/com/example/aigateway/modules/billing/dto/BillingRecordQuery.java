package com.example.aigateway.modules.billing.dto;

import com.example.aigateway.common.response.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class BillingRecordQuery extends PageQuery {

    private Integer bizType;
}
