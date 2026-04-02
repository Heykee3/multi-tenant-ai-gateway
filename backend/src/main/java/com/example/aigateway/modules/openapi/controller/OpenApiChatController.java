package com.example.aigateway.modules.openapi.controller;

import com.example.aigateway.modules.openapi.dto.ChatCompletionRequest;
import com.example.aigateway.modules.openapi.service.OpenApiGatewayService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "OpenAPI")
@RestController
@RequestMapping("/openapi/v1/chat")
@RequiredArgsConstructor
public class OpenApiChatController {

    private final OpenApiGatewayService openApiGatewayService;

    @PostMapping("/completions")
    public Map<String, Object> chat(@Valid @RequestBody ChatCompletionRequest request) {
        return openApiGatewayService.chat(request);
    }
}
