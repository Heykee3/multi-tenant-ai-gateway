package com.example.aigateway;

import com.example.aigateway.common.security.UserPrincipal;
import com.example.aigateway.modules.apikey.controller.TenantApiKeyController;
import com.example.aigateway.modules.apikey.dto.ApiKeyCreateRequest;
import com.example.aigateway.modules.apikey.service.ApiKeyService;
import com.example.aigateway.modules.apikey.vo.ApiKeySecretVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TenantApiKeyControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private ApiKeyService apiKeyService;

    @BeforeEach
    void setUp() {
        apiKeyService = Mockito.mock(ApiKeyService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new TenantApiKeyController(apiKeyService)).build();
        UserPrincipal principal = UserPrincipal.builder().userId(1L).tenantId(1L).username("tenant_admin").build();
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(principal, null));
    }

    @Test
    void shouldCreateApiKey() throws Exception {
        ApiKeySecretVO secretVO = new ApiKeySecretVO();
        secretVO.setSecret("sk_xxx");
        Mockito.when(apiKeyService.create(Mockito.anyLong(), Mockito.anyLong(), Mockito.any())).thenReturn(secretVO);
        ApiKeyCreateRequest request = new ApiKeyCreateRequest();
        request.setAppId(1L);
        request.setKeyName("prod");
        request.setRateLimitQps(10);
        request.setDailyQuota(100L);

        mockMvc.perform(post("/api/tenant/api-keys")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}
