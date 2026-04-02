package com.example.aigateway.modules.task.vo;

import lombok.Data;

@Data
public class TaskVO {

    private Long id;
    private Long fileId;
    private String fileName;
    private Integer taskType;
    private Integer status;
    private Integer retryCount;
    private String errorMessage;
    private String resultSummary;
    private String startedAt;
    private String finishedAt;
    private String createdAt;
}
