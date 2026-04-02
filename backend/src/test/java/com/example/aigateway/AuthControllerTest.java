package com.example.aigateway;

import com.example.aigateway.modules.auth.controller.AuthController;
import com.example.aigateway.modules.auth.dto.LoginRequest;
import com.example.aigateway.modules.auth.service.AuthService;
import com.example.aigateway.modules.auth.vo.LoginResponseVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = Mockito.mock(AuthService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(authService)).build();
    }

    @Test
    void shouldLogin() throws Exception {
        LoginResponseVO response = new LoginResponseVO();
        response.setAccessToken("token");
        Mockito.when(authService.login(Mockito.any(), Mockito.any())).thenReturn(response);
        LoginRequest request = new LoginRequest();
        request.setUsername("tenant_admin");
        request.setPassword("Admin@123456");
        request.setTenantCode("demo-tenant");

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
