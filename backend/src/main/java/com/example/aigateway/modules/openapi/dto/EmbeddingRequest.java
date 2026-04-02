package com.example.aigateway.modules.openapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EmbeddingRequest {

    @NotBlank(message = "model不能为空")
    private String model;
    @NotNull(message = "input不能为空")
    private Object input;
}
