package com.example.aigateway.common.security;

import com.example.aigateway.common.constant.SecurityConstants;
import com.example.aigateway.common.context.TenantContext;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return !uri.startsWith("/api/")
                || "/api/auth/login".equals(uri)
                || uri.startsWith("/api/mock/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader(SecurityConstants.AUTHORIZATION_HEADER);
        if (StringUtils.startsWith(authorization, SecurityConstants.BEARER_PREFIX)
                && !authorization.startsWith(SecurityConstants.BEARER_PREFIX + SecurityConstants.API_KEY_PREFIX)) {
            String token = authorization.substring(SecurityConstants.BEARER_PREFIX.length());
            try {
                UserPrincipal principal = jwtService.parseUser(token);
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
                authentication.setDetails(principal);
                SecurityContextHolder.getContext().setAuthentication(authentication);
                TenantContext.setTenantId(principal.getTenantId());
            } catch (JwtException exception) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}
