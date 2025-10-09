package org.bisag.JKRevenue.repository;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Repository;

@Repository
public class TokenBlacklistRepository {
 private Set<String> blacklistedTokens = new HashSet<>();

    public void addTokenToBlacklist(String token) {
        blacklistedTokens.add(token);
    }

    public boolean isTokenBlacklisted(String token) {
        return blacklistedTokens.contains(token);
    }

    //  @Autowired
    // private RedisTemplate<String, String> redisTemplate;

    // private static final String PREFIX = "blacklisted_token:";

    // public void addTokenToBlacklist(String token, long expiryInSeconds) {
    //     ValueOperations<String, String> ops = redisTemplate.opsForValue();
    //     ops.set(PREFIX + token, "true", Duration.ofSeconds(expiryInSeconds));
    // }

    // public boolean isTokenBlacklisted(String token) {
    //     ValueOperations<String, String> ops = redisTemplate.opsForValue();
    //     return ops.get(PREFIX + token) != null;
    // }
}
