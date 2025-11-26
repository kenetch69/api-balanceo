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

    private Bucket createBucket(String key) {
        Bandwidth limit = Bandwidth.classic(100, Refill.intervally(100, Duration.ofHours(1)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}
