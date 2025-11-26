package com.portafolio.apibalanceo.application;

import com.portafolio.apibalanceo.domain.dto.LoginRequest;
import com.portafolio.apibalanceo.domain.dto.LoginResponse;
import com.portafolio.apibalanceo.domain.dto.RegisterRequest;

import java.util.UUID;

public interface AuthService {
    
    LoginResponse login(LoginRequest request);
    
    LoginResponse register(RegisterRequest request);
    
    void logout(String token);
    
    void revokeAllUserTokens(UUID userId);
    
    boolean isTokenValid(String token);
}