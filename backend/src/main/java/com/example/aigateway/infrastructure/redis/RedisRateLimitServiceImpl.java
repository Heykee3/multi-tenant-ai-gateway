package com.example.aigateway.infrastructure.redis;

import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisRateLimitServiceImpl implements RedisRateLimitService {

    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public void checkQps(String dimensionKey, int qps) {
        if (qps <= 0) {
            return;
        }
        String key = "qps:" + dimensionKey + ":" + (System.currentTimeMillis() / 1000);
        Long count = stringRedisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            stringRedisTemplate.expire(key, 2, TimeUnit.SECONDS);
        }
        if (count != null && count > qps) {
            throw new BusinessException(ErrorCodeEnum.TOO_MANY_REQUESTS);
        }
    }

    @Override
    public void checkDailyQuota(String dimensionKey, long quota) {
        if (quota <= 0) {
            return;
        }
        String key = "quota:" + dimensionKey + ":" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String value = stringRedisTemplate.opsForValue().get(key);
        long current = value == null ? 0L : Long.parseLong(value);
        if (current >= quota) {
            throw new BusinessException(ErrorCodeEnum.DAILY_QUOTA_EXCEEDED);
        }
    }

    @Override
    public void incrementDailyUsage(String dimensionKey) {
        String key = "quota:" + dimensionKey + ":" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        Long count = stringRedisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            stringRedisTemplate.expire(key, 2, TimeUnit.DAYS);
        }
    }
}
