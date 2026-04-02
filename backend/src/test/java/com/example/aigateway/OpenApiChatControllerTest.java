package com.example.aigateway;

import com.example.aigateway.modules.openapi.controller.OpenApiChatController;
import com.example.aigateway.modules.openapi.dto.ChatCompletionRequest;
import com.example.aigateway.modules.openapi.dto.ChatMessageDTO;
import com.example.aigateway.modules.openapi.service.OpenApiGatewayService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OpenApiChatControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private OpenApiGatewayService openApiGatewayService;

    @BeforeEach
    void setUp() {
        openApiGatewayService = Mockito.mock(OpenApiGatewayService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new OpenApiChatController(openApiGatewayService)).build();
    }

    @Test
    void shouldCallChatEndpoint() throws Exception {
        Mockito.when(openApiGatewayService.chat(Mockito.any())).thenReturn(Map.of("id", "chatcmpl-001"));
        ChatMessageDTO message = new ChatMessageDTO();
        message.setRole("user");
        message.setContent("hello");
        ChatCompletionRequest request = new ChatCompletionRequest();
        request.setModel("gpt-4.1-mini");
        request.setMessages(List.of(message));

        mockMvc.perform(post("/openapi/v1/chat/completions")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("chatcmpl-001"));
    }
}
