package com.example.aigateway.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtService {

    private final SecretKey signingKey;
    private final long expireSeconds;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expire-seconds}") long expireSeconds) {
        byte[] bytes = secret.length() >= 32
                ? secret.getBytes(StandardCharsets.UTF_8)
                : Decoders.BASE64.decode("Q2hhbmdlTWVUb0FTdHJvbmdKd3RTZWNyZXRGb3JMb2NhbERldmVsb3BtZW50T25seTEyMzQ1Ng==");
        this.signingKey = Keys.hmacShaKeyFor(bytes);
        this.expireSeconds = expireSeconds;
    }

    public String generateToken(UserPrincipal principal) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(principal.getUserId()))
                .claim("tenantId", principal.getTenantId())
                .claim("tenantName", principal.getTenantName())
                .claim("username", principal.getUsername())
                .claim("userType", principal.getUserType())
                .claim("roles", principal.getRoles())
                .claim("permissions", principal.getPermissions())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expireSeconds)))
                .signWith(signingKey)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    @SuppressWarnings("unchecked")
    public UserPrincipal parseUser(String token) {
        Claims claims = parseClaims(token);
        return UserPrincipal.builder()
                .userId(Long.valueOf(claims.getSubject()))
                .tenantId(claims.get("tenantId", Long.class))
                .tenantName(claims.get("tenantName", String.class))
                .username(claims.get("username", String.class))
                .userType(claims.get("userType", Integer.class))
                .roles((List<String>) claims.get("roles", List.class))
                .permissions((List<String>) claims.get("permissions", List.class))
                .build();
    }

    public long getExpireSeconds() {
        return expireSeconds;
    }
}
