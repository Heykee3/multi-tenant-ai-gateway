package com.example.aigateway.common.security;

import com.example.aigateway.common.context.RequestContextHolder;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.util.JsonUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        if (request.getRequestURI().startsWith("/openapi/")) {
            response.getWriter().write(JsonUtils.toJson(Map.of(
                    "error", Map.of(
                            "code", ErrorCodeEnum.FORBIDDEN.getCode(),
                            "message", ErrorCodeEnum.FORBIDDEN.getMessage(),
                            "requestId", RequestContextHolder.getRequestId()
                    )
            )));
            return;
        }
        response.getWriter().write(JsonUtils.toJson(ApiResponse.failure(ErrorCodeEnum.FORBIDDEN)));
    }
}
