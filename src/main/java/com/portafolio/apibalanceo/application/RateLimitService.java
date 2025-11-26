package com.portafolio.apibalanceo.application;

public interface RateLimitService {
    boolean tryConsume(String key, int tokens);
    boolean isAllowed(String key);
    void resetLimit(String key);
}
