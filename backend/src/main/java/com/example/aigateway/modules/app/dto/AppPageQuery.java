package com.example.aigateway.modules.app.dto;

import com.example.aigateway.common.response.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AppPageQuery extends PageQuery {

    private String appName;
    private Integer status;
}
