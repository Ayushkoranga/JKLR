package org.bisag.JKRevenue.security.ratelimit;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.bisag.JKRevenue.security.jwt.JwtUtils;
import org.bisag.JKRevenue.utils.Console;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class RateLimitAspect {

    @Autowired
    Console console;

    private final RedisRateLimiter limiter;
    private final JwtUtils jwtUtils;

    public RateLimitAspect(RedisRateLimiter limiter, JwtUtils jwtUtils) {
        this.limiter = limiter;
        this.jwtUtils = jwtUtils;
    }

    @Around("@annotation(org.bisag.JKRevenue.security.ratelimit.RateLimited)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        Method method = ((MethodSignature) pjp.getSignature()).getMethod();
        RateLimited annotation = method.getAnnotation(RateLimited.class);

        String baseKey = annotation.key().isEmpty() ? method.getName() : annotation.key();

        // values for rate limit bucket
        int capacity, duration;
        String unitStr;

        switch (baseKey) {
            case "forms" -> {
                capacity = 1;
                duration = 30;
                unitStr = "SECONDS";
            }
            // case "mutationForm" -> {
            //     capacity = 1;
            //     duration = 5;
            //     unitStr = "SECONDS";
            // }
            case "auth" -> {
                capacity = 2;
                duration = 1;
                unitStr = "MINUTES";
            }
            case "generateToken" -> {
                capacity = 3;
                duration = 1;
                unitStr = "MINUTES";
            }
            default -> {
                capacity = 10;
                duration = 1;
                unitStr = "MINUTES";
            }
        }

        TimeUnit unit = TimeUnit.valueOf(unitStr.toUpperCase());

        long windowMillis = unit.toMillis(duration);
        int expireSeconds = (int) (windowMillis / 1000) + 1;

        // console.log(
        // "basekey: %s, capacity: %s, duration: %s, unitStr: %s, unit: %s,
        // windowMillis: %s, expireSeconds: %s",
        // baseKey, capacity, duration, unitStr, unit, windowMillis, expireSeconds);

        // get request
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            // not in HTTP request context — allow by default
            return pjp.proceed();
        }
        HttpServletRequest request = attrs.getRequest();

        // build redis key
        String redisKey = "ratelimit:" + baseKey;
        String userId = null;
        if (annotation.perUser()) {
            String token = jwtUtils.extractJwtToken(request);
            userId = jwtUtils.getUserNameFromJwtToken(token);
            if (userId != null && !userId.isBlank()) {
                redisKey += ":user:" + userId;
            }
        }

        String clientIp = null;
        if (annotation.perIp() || (annotation.perUser() && userId == null)) {
            clientIp = getClientIp(request);
            redisKey += ":ip:" + clientIp;
        }

        long now = System.currentTimeMillis();

        long count = limiter.recordAndCount(redisKey, now, windowMillis, expireSeconds);

        if (count > capacity) {
            // Retry-After
            long retryAfterSeconds = unit.toSeconds(duration);
            return ResponseEntity.status(429)
                    .body("Too Many Requests. Retry After, " + String.valueOf(retryAfterSeconds) + " seconds.");
        }

        return pjp.proceed();
    }

    private String getClientIp(HttpServletRequest request) {
        String xf = request.getHeader("X-Forwarded-For");
        if (xf == null || xf.isBlank())
            return request.getRemoteAddr();
        return xf.split(",")[0].trim();
    }
}
