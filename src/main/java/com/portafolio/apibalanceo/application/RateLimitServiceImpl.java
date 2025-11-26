package com.portafolio.apibalanceo.application;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitServiceImpl implements RateLimitService {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Override
    public boolean tryConsume(String key, int tokens) {
        Bucket bucket = buckets.computeIfAbsent(key, this::createBucket);
        return bucket.tryConsume(tokens);
    }

    @Override
    public boolean isAllowed(String key) {
        Bucket bucket = buckets.computeIfAbsent(key, this::createBucket);
        return bucket.getAvailableTokens() > 0;
    }

    @Override
    public void resetLimit(String key) {
        buckets.remove(key);
    }

    // Configuraciones específicas por tipo de endpoint
    private Bucket createBucket(String key) {
        if (key.startsWith("login:")) {
            // 5 intentos cada 15 minutos para login
            return Bucket.builder()
                    .addLimit(Bandwidth.classic(5, Refill.intervally(5, Duration.ofMinutes(15))))
                    .build();
        }

        if (key.startsWith("register:")) {
            // 3 registros cada hora por IP
            return Bucket.builder()
                    .addLimit(Bandwidth.classic(3, Refill.intervally(3, Duration.ofHours(1))))
                    .build();
        }

        if (key.startsWith("balance:")) {
            // 100 requests por hora para balance
            return Bucket.builder()
                    .addLimit(Bandwidth.classic(100, Refill.intervally(100, Duration.ofHours(1))))
                    .build();
        }

        // Default: muy restrictivo
        return Bucket.builder()
                .addLimit(Bandwidth.classic(10, Refill.intervally(10, Duration.ofMinutes(10))))
                .build();
    }



}
