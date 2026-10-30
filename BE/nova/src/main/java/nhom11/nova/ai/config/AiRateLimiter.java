package nhom11.nova.ai.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class AiRateLimiter {
    private final Cache<String, AtomicInteger> hits =
            Caffeine.newBuilder().expireAfterWrite(Duration.ofMinutes(1)).build();
    public void check(String key) {
        if (hits.get(key, k -> new AtomicInteger()).incrementAndGet() > 20)
            throw new AppException(ErrorCode.AI_RATE_LIMITED);
    }
}
