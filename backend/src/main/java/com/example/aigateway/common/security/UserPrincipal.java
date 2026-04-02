package com.example.aigateway.common.security;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Getter
@Builder
public class UserPrincipal {

    private Long userId;
    private Long tenantId;
    private String tenantName;
    private String username;
    private Integer userType;
    private List<String> roles;
    private List<String> permissions;

    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<String> values = permissions == null ? Collections.emptyList() : permissions;
        return values.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toSet());
    }
}
