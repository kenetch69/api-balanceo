package com.portafolio.apibalanceo.infrastructure.repository;

import com.portafolio.apibalanceo.domain.entity.JwtToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JwtTokenRepository extends JpaRepository<JwtToken, UUID> {

    Optional<JwtToken> findByTokenHash(String tokenHash);
    
    @Query("SELECT jt FROM JwtToken jt WHERE jt.user.id = :userId AND jt.isRevoked = false AND jt.expiresAt > :now")
    List<JwtToken> findActiveTokensByUserId(@Param("userId") UUID userId, @Param("now") Instant now);
    
    @Modifying
    @Query("UPDATE JwtToken jt SET jt.isRevoked = true WHERE jt.user.id = :userId")
    void revokeAllUserTokens(@Param("userId") UUID userId);
    
    @Modifying
    @Query("DELETE FROM JwtToken jt WHERE jt.expiresAt < :now")
    void deleteExpiredTokens(@Param("now") Instant now);
    
    @Query("SELECT jt FROM JwtToken jt WHERE jt.tokenHash = :tokenHash AND jt.isRevoked = false AND jt.expiresAt > :now")
    Optional<JwtToken> findValidToken(@Param("tokenHash") String tokenHash, @Param("now") Instant now);
}