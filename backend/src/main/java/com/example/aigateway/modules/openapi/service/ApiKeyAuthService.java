package com.example.aigateway.modules.openapi.service;

import com.example.aigateway.common.security.OpenApiPrincipal;
import jakarta.servlet.http.HttpServletRequest;

public interface ApiKeyAuthService {

    OpenApiPrincipal authenticate(String secret, HttpServletRequest request);
}
