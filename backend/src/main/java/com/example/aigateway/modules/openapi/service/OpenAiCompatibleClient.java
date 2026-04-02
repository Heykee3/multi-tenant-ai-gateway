package com.example.aigateway.modules.openapi.service;

import com.example.aigateway.modules.openapi.dto.ChatCompletionRequest;
import com.example.aigateway.modules.openapi.dto.EmbeddingRequest;
import com.example.aigateway.modules.provider.entity.ModelProvider;
import java.util.List;
import java.util.Map;

public interface OpenAiCompatibleClient {

    ChatResult chat(ModelProvider provider, ChatCompletionRequest request);

    EmbeddingResult embeddings(ModelProvider provider, EmbeddingRequest request);

    record ChatResult(String content, long promptTokens, long completionTokens, Map<String, Object> responseBody) {
    }

    record EmbeddingResult(List<List<Double>> embeddings, long totalTokens, Map<String, Object> responseBody) {
    }
}
