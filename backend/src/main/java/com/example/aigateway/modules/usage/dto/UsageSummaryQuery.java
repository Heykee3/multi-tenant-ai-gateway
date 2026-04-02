package com.example.aigateway.modules.usage.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UsageSummaryQuery {

    @NotBlank(message = "dimension不能为空")
    private String dimension;
    private Long appId;
    private String modelCode;
    @NotBlank(message = "startDate不能为空")
    private String startDate;
    @NotBlank(message = "endDate不能为空")
    private String endDate;
}
