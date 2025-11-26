package com.portafolio.apibalanceo.domain.dto;

import java.time.Instant;
import java.util.List;

public record LoginResponse(
    String token,
    String tokenType,
    Instant expiresAt,
    UserInfo user
) {
    public static LoginResponse of(String token, Instant expiresAt, UserInfo user) {
        return new LoginResponse(token, "Bearer", expiresAt, user);
    }
    
    public record UserInfo(
        String username,
        String email,
        String firstName,
        String lastName,
        List<String> roles
    ) {}
}