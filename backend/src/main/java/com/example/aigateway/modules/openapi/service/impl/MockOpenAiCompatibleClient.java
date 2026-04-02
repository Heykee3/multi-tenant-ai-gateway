package com.example.aigateway.modules.openapi.service.impl;

import com.example.aigateway.modules.openapi.dto.ChatCompletionRequest;
import com.example.aigateway.modules.openapi.dto.EmbeddingRequest;
import com.example.aigateway.modules.openapi.service.OpenAiCompatibleClient;
import com.example.aigateway.modules.provider.entity.ModelProvider;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class MockOpenAiCompatibleClient implements OpenAiCompatibleClient {

    @Override
    public ChatResult chat(ModelProvider provider, ChatCompletionRequest request) {
        String lastUserMessage = request.getMessages().stream()
                .reduce((first, second) -> second)
                .map(item -> item.getContent())
                .orElse("你好");
        String content = "Mock response: " + lastUserMessage;
        long promptTokens = estimateTokens(request.getMessages().stream().map(item -> item.getContent()).toList());
        long completionTokens = Math.max(16, content.length() / 4L);
        Map<String, Object> body = new HashMap<>();
        body.put("id", "chatcmpl-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        body.put("object", "chat.completion");
        body.put("created", Instant.now().getEpochSecond());
        body.put("model", request.getModel());
        body.put("choices", List.of(Map.of(
                "index", 0,
                "message", Map.of("role", "assistant", "content", content),
                "finish_reason", "stop"
        )));
        body.put("usage", Map.of(
                "prompt_tokens", promptTokens,
                "completion_tokens", completionTokens,
                "total_tokens", promptTokens + completionTokens
        ));
        return new ChatResult(content, promptTokens, completionTokens, body);
    }

    @Override
    public EmbeddingResult embeddings(ModelProvider provider, EmbeddingRequest request) {
        List<String> inputs = normalizeInputs(request.getInput());
        List<List<Double>> vectors = new ArrayList<>();
        List<Map<String, Object>> data = new ArrayList<>();
        for (int i = 0; i < inputs.size(); i++) {
            List<Double> vector = buildVector(inputs.get(i));
            vectors.add(vector);
            data.add(Map.of(
                    "object", "embedding",
                    "index", i,
                    "embedding", vector
            ));
        }
        long totalTokens = estimateTokens(inputs);
        Map<String, Object> body = new HashMap<>();
        body.put("object", "list");
        body.put("data", data);
        body.put("model", request.getModel());
        body.put("usage", Map.of(
                "prompt_tokens", totalTokens,
                "total_tokens", totalTokens
        ));
        return new EmbeddingResult(vectors, totalTokens, body);
    }

    private List<String> normalizeInputs(Object input) {
        if (input instanceof String text) {
            return List.of(text);
        }
        if (input instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        return List.of(String.valueOf(input));
    }

    private List<Double> buildVector(String input) {
        int seed = Math.abs(input.hashCode());
        List<Double> vector = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            vector.add(((seed + i * 17) % 1000) / 1000.0D);
        }
        return vector;
    }

    private long estimateTokens(List<String> texts) {
        return texts.stream().mapToLong(text -> Math.max(1, text.length() / 4L)).sum();
    }
}
