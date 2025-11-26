package com.portafolio.apibalanceo.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Username can only contain letters, numbers, dots, underscores and hyphens")
    String username,
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    @Pattern(regexp = "^[\\p{Print}&&[^<>\"'&]]+$", message = "Password contains invalid characters")
    String password
) {
    
    // Sanitización automática al crear el record
    public LoginRequest {
        username = username != null ? username.trim().toLowerCase() : null;
        password = password != null ? password.trim() : null;
    }
    
    // Método adicional para validación personalizada
    public boolean isValid() {
        return username != null && password != null &&
               !username.isBlank() && !password.isBlank() &&
               username.length() >= 3 && username.length() <= 20 &&
               password.length() >= 8 && password.length() <= 128;
    }
}