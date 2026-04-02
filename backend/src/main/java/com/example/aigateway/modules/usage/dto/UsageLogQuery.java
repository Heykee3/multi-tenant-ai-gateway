package com.example.aigateway.modules.usage.dto;

import com.example.aigateway.common.response.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UsageLogQuery extends PageQuery {

    private Long appId;
    private String modelCode;
    private Integer requestStatus;
    private String startTime;
    private String endTime;
}
