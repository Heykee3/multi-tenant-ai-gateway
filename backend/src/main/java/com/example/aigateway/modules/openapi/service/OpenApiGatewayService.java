package com.example.aigateway.modules.openapi.service;

import com.example.aigateway.modules.openapi.dto.ChatCompletionRequest;
import com.example.aigateway.modules.openapi.dto.EmbeddingRequest;
import com.example.aigateway.modules.openapi.vo.OpenApiFileUploadResponseVO;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;

public interface OpenApiGatewayService {

    Map<String, Object> chat(ChatCompletionRequest request);

    Map<String, Object> embeddings(EmbeddingRequest request);

    OpenApiFileUploadResponseVO uploadFile(String purpose, MultipartFile file);
}
