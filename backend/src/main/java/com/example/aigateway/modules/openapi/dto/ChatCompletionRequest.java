package com.example.aigateway.modules.openapi.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
public class ChatCompletionRequest {

    @NotBlank(message = "model不能为空")
    private String model;
    @Valid
    @NotEmpty(message = "messages不能为空")
    private List<ChatMessageDTO> messages;
    private BigDecimal temperature;
    private Boolean stream;
}
