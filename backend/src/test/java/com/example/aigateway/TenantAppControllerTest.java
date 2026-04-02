package com.example.aigateway;

import com.example.aigateway.modules.app.controller.TenantAppController;
import com.example.aigateway.modules.app.service.AppService;
import com.example.aigateway.common.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TenantAppControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AppService appService = Mockito.mock(AppService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new TenantAppController(appService)).build();
        UserPrincipal principal = UserPrincipal.builder().userId(1L).tenantId(1L).username("tenant_admin").build();
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(principal, null));
    }

    @Test
    void shouldExposeAppListEndpoint() throws Exception {
        mockMvc.perform(get("/api/tenant/apps"))
                .andExpect(status().isOk());
    }
}
