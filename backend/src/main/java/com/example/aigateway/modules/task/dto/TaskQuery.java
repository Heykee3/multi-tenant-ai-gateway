package com.example.aigateway.modules.task.dto;

import com.example.aigateway.common.response.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class TaskQuery extends PageQuery {

    private Long appId;
    private Integer status;
}
