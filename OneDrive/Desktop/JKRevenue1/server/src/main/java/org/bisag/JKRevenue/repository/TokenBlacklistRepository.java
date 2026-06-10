package org.bisag.JKRevenue.repository;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Repository;

@Repository
public class TokenBlacklistRepository {
 
        //this method is used to store token in in-memory
   // private Set<String> blacklistedTokens = new HashSet<>();
    // public void addTokenToBlacklist(String token) {
    //     blacklistedTokens.add(token);
    // }
    // public boolean isTokenBlacklisted(String token) {
    //     return blacklistedTokens.contains(token);
    // }

     @Autowired
    private RedisTemplate<String, String> redisTemplate;

    
    public void addTokenToBlacklist(String token) {
        redisTemplate.opsForValue().set(token, "blacklisted", 1, TimeUnit.HOURS);
    }

    public boolean isTokenBlacklisted(String token) {
        return redisTemplate.hasKey(token);
    }
}
