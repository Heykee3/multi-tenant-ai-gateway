package com.example.aigateway.modules.openapi.controller;

import com.example.aigateway.modules.openapi.dto.EmbeddingRequest;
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
@RequestMapping("/openapi/v1")
@RequiredArgsConstructor
public class OpenApiEmbeddingController {

    private final OpenApiGatewayService openApiGatewayService;

    @PostMapping("/embeddings")
    public Map<String, Object> embeddings(@Valid @RequestBody EmbeddingRequest request) {
        return openApiGatewayService.embeddings(request);
    }
}
