package com.example.aigateway.modules.openapi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatMessageDTO {

    @NotBlank(message = "role不能为空")
    private String role;
    @NotBlank(message = "content不能为空")
    private String content;
}
