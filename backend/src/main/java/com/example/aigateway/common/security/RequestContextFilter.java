package com.example.aigateway.common.security;

import com.example.aigateway.common.constant.SecurityConstants;
import com.example.aigateway.common.context.RequestContext;
import com.example.aigateway.common.context.RequestContextHolder;
import com.example.aigateway.common.context.TenantContext;
import com.example.aigateway.common.util.CodeGenerator;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component("appRequestContextFilter")
public class RequestContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String requestId = request.getHeader(SecurityConstants.REQUEST_ID_HEADER);
        if (requestId == null || requestId.isBlank()) {
            requestId = CodeGenerator.generateRequestId();
        }
        RequestContextHolder.set(RequestContext.builder()
                .requestId(requestId)
                .traceId(requestId)
                .build());
        MDC.put("requestId", requestId);
        response.setHeader(SecurityConstants.REQUEST_ID_HEADER, requestId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove("requestId");
            RequestContextHolder.clear();
            TenantContext.clear();
        }
    }
}
