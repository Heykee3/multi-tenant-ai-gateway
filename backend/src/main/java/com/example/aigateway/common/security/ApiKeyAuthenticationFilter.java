package com.example.aigateway.common.security;

import com.example.aigateway.common.constant.SecurityConstants;
import com.example.aigateway.common.context.TenantContext;
import com.example.aigateway.modules.openapi.service.ApiKeyAuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final ApiKeyAuthService apiKeyAuthService;

    public ApiKeyAuthenticationFilter(ApiKeyAuthService apiKeyAuthService) {
        this.apiKeyAuthService = apiKeyAuthService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/openapi/v1/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader(SecurityConstants.AUTHORIZATION_HEADER);
        if (StringUtils.startsWith(authorization, SecurityConstants.BEARER_PREFIX)) {
            String secret = authorization.substring(SecurityConstants.BEARER_PREFIX.length());
            OpenApiPrincipal principal = apiKeyAuthService.authenticate(secret, request);
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(principal, null,
                            List.of(new SimpleGrantedAuthority("OPENAPI_CALL")));
            authentication.setDetails(principal);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            TenantContext.setTenantId(principal.getTenantId());
        }
        filterChain.doFilter(request, response);
    }
}
