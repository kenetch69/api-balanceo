package com.portafolio.apibalanceo.application;

import com.portafolio.apibalanceo.domain.dto.LoginRequest;
import com.portafolio.apibalanceo.domain.dto.LoginResponse;
import com.portafolio.apibalanceo.domain.dto.RegisterRequest;
import com.portafolio.apibalanceo.domain.entity.JwtToken;
import com.portafolio.apibalanceo.domain.entity.Role;
import com.portafolio.apibalanceo.domain.entity.User;
import com.portafolio.apibalanceo.domain.entity.UserRole;
import com.portafolio.apibalanceo.infrastructure.repository.JwtTokenRepository;
import com.portafolio.apibalanceo.infrastructure.repository.RoleRepository;
import com.portafolio.apibalanceo.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtTokenRepository jwtTokenRepository;
    private final JwtEncoder jwtEncoder;
    private final PasswordEncoder passwordEncoder;
    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
    private static final Pattern VALID_USERNAME = Pattern.compile("^[a-zA-Z0-9._-]{3,20}$");

    private Integer failedLoginAttempts = 0;
    private Instant lockedUntil;

    private String sanitizeUsername(String username) {
        if (username == null) return null;

        // 1. Trim espacios
        String sanitized = username.trim().toLowerCase();

        // 2. Validar longitud
        if (sanitized.length() < 3 || sanitized.length() > 20) {
            throw new RuntimeException("Invalid credentials");
        }

        // 3. Validar caracteres especiales
        if (!VALID_USERNAME.matcher(sanitized).matches()) {
            log.warn("Invalid characters in username attempt: {}", username);
            throw new RuntimeException("Invalid credentials");
        }

        // 4. Prevenir inyección SQL (aunque uses JPA)
        if (sanitized.contains("'") || sanitized.contains("\"") ||
                sanitized.contains(";") || sanitized.contains("--") ||
                sanitized.toLowerCase().contains("union") ||
                sanitized.toLowerCase().contains("select")) {
            log.warn("Potential SQL injection attempt: {}", username);
            throw new RuntimeException("Invalid credentials");
        }

        return sanitized;
    }


    @Override
    public LoginResponse login(LoginRequest request) {

        String sanitizedUsername = sanitizeUsername(request.username());

        User user = userRepository.findByUsernameWithRoles(sanitizedUsername)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }

        if (!user.getIsActive()) {
            throw new RuntimeException("Account is disabled");
        }

        return generateTokenResponse(user);
    }

    @Override
    public LoginResponse register(RegisterRequest request) {
        String sanitizedUsername = sanitizeUsername(request.username());

        if (userRepository.existsByUsername(sanitizedUsername)) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .firstName(request.firstName())
                .lastName(request.lastName())
                .isActive(true)
                .isVerified(false)
                .build();

        user = userRepository.save(user);

        // Assign USER role by default
        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new RuntimeException("Default role not found"));

        UserRole assignment = UserRole.builder()
                .user(user)
                .role(userRole)
                .build();

        user.setUserRoles(List.of(assignment));
        user = userRepository.save(user);

        return generateTokenResponse(user);
    }

    @Override
    public void logout(String token) {
        String tokenHash = hashToken(token);
        jwtTokenRepository.findByTokenHash(tokenHash)
                .ifPresent(jwtToken -> {
                    jwtToken.setIsRevoked(true);
                    jwtTokenRepository.save(jwtToken);
                });
    }

    @Override
    public void revokeAllUserTokens(UUID userId) {
        jwtTokenRepository.revokeAllUserTokens(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isTokenValid(String token) {
        String tokenHash = hashToken(token);
        return jwtTokenRepository.findValidToken(tokenHash, Instant.now()).isPresent();
    }

    private LoginResponse generateTokenResponse(User user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(1, ChronoUnit.HOURS);

        List<String> roles = user.getUserRoles().stream()
                .map(ur -> ur.getRole().getName())
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("api-balanceo")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(user.getUsername())
                .claim("userId", user.getId().toString())
                .claim("roles", roles)
                .build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();

        // Save token to database
        JwtToken jwtToken = JwtToken.builder()
                .user(user)
                .tokenHash(hashToken(token))
                .expiresAt(expiresAt)
                .isRevoked(false)
                .build();

        jwtTokenRepository.save(jwtToken);

        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo(
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                roles
        );

        return LoginResponse.of(token, expiresAt, userInfo);
    }

    private String hashToken(String token) {
        return String.valueOf(token.hashCode());
    }
}