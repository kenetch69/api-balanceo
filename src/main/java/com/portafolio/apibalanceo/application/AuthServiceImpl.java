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

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtTokenRepository jwtTokenRepository;
    private final JwtEncoder jwtEncoder;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsernameWithRoles(request.username())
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
        if (userRepository.existsByUsername(request.username())) {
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