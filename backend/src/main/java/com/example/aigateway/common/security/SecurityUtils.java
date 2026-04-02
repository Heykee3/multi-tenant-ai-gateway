package com.example.aigateway.common.security;

import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static UserPrincipal currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new BusinessException(ErrorCodeEnum.UNAUTHORIZED);
        }
        return principal;
    }

    public static OpenApiPrincipal currentOpenApiPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof OpenApiPrincipal principal)) {
            throw new BusinessException(ErrorCodeEnum.API_KEY_INVALID);
        }
        return principal;
    }
}
