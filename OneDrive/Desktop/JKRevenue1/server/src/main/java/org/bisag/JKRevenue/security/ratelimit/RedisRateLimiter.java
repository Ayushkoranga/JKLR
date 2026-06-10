package org.bisag.JKRevenue.security.ratelimit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.UUID;

@Service
public class RedisRateLimiter {

    private final StringRedisTemplate redisTemplate;
    private final DefaultRedisScript<Long> redisScript;

    // Atomic Lua script (remove old, add current, get count, set TTL)
    private static final String LUA_SCRIPT = "redis.call('ZREMRANGEBYSCORE', KEYS[1], 0, ARGV[2])\n" +
            "redis.call('ZADD', KEYS[1], ARGV[1], ARGV[3])\n" +
            "local cnt = redis.call('ZCARD', KEYS[1])\n" +
            "redis.call('EXPIRE', KEYS[1], ARGV[4])\n" +
            "return cnt";

    public RedisRateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.redisScript = new DefaultRedisScript<>();
        this.redisScript.setScriptText(LUA_SCRIPT);
        this.redisScript.setResultType(Long.class);
    }

    /**
     * Perform sliding-window insert and return count inside window.
     *
     * @param key           redis key (ZSET)
     * @param nowMillis     current timestamp in ms
     * @param windowMillis  window size in ms
     * @param expireSeconds TTL in seconds on the key (housekeeping)
     * @return number of requests recorded inside the window after adding this event
     */
    public long recordAndCount(String key, long nowMillis, long windowMillis, int expireSeconds) {
        // member must be unique per call
        String member = nowMillis + "-" + UUID.randomUUID().toString();
        String nowStr = String.valueOf(nowMillis);
        String windowStartStr = String.valueOf(nowMillis - windowMillis);
        String expireStr = String.valueOf(expireSeconds);

        Long result = redisTemplate.execute(redisScript,
                Collections.singletonList(key),
                nowStr, windowStartStr, member, expireStr);

        return result == null ? 0L : result;
    }
}
