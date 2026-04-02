package com.example.aigateway.modules.provider.dto;

import com.example.aigateway.common.response.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ModelPageQuery extends PageQuery {

    private Long providerId;
    private Integer modelType;
    private Integer enabled;
}
