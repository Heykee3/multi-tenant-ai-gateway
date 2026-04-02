package com.example.aigateway.common.security;

import java.util.Collection;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("permissionChecker")
public class PermissionChecker {

    public boolean hasPermission(String permission) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        Collection<?> authorities = authentication.getAuthorities();
        return authorities.stream()
                .filter(GrantedAuthority.class::isInstance)
                .map(GrantedAuthority.class::cast)
                .anyMatch(item -> permission.equals(item.getAuthority()));
    }
}
