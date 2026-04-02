package com.example.aigateway.modules.task.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TaskCreateRequest {

    @NotNull(message = "fileId不能为空")
    private Long fileId;

    @NotNull(message = "taskType不能为空")
    private Integer taskType;
}
