package com.example.aigateway.infrastructure.redis;

public interface RedisRateLimitService {

    void checkQps(String dimensionKey, int qps);

    void checkDailyQuota(String dimensionKey, long quota);

    void incrementDailyUsage(String dimensionKey);
}
