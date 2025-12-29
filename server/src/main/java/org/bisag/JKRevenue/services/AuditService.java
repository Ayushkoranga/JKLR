package org.bisag.JKRevenue.services;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.bisag.JKRevenue.audit.AuditEvent;
import org.bisag.JKRevenue.audit.AuditLogMapper;
import org.bisag.JKRevenue.models.AuditLogs;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.AuditAction;
import org.bisag.JKRevenue.repository.AuditLogRepository;
import org.bisag.JKRevenue.repository.UserRepository;
import org.bisag.JKRevenue.security.services.UserDetailsImpl;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository repository;
    private final RedisService redis;
    private final UserRepository userRepository;

    @SuppressWarnings("null")
    public void publish(AuditEvent event) {

        enrichWithUserContext(event);

        // 1️⃣ Persist (Postgres)
        repository.save(AuditLogMapper.fromEvent(event));

        // 2️⃣ Track active users (Redis)
        trackActiveUsers(event);

        // 3️⃣ Increment metrics (daily / role / geo)
        incrementMetrics(event);
    }

    private void enrichWithUserContext(AuditEvent event) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetailsImpl user) {
            // WHO
            event.setUserId(user.getId());
            event.setAuthenticated(true);
        }
    }

    public AuditEvent captureBeforeAfterDiff(User before, User after, HttpServletRequest httpRequest)
            throws JsonProcessingException {
        // Capture the "before" state
        Map<String, Object> beforeState = new HashMap<>();
        Map<String, Object> afterState = new HashMap<>();

        beforeState.put("identifier", "BEFORE");
        // Conditionally populate before/after states based on the data available
        Optional.ofNullable(before.getFirstname())
                .filter(value -> !value.equals(after.getFirstname()))
                .ifPresent(value -> {
                    beforeState.put("firstName", before.getFirstname());
                    afterState.put("firstName", after.getFirstname());
                });

        Optional.ofNullable(before.getMiddlename())
                .filter(value -> !value.equals(after.getMiddlename()))
                .ifPresent(value -> {
                    beforeState.put("middleName", before.getMiddlename());
                    afterState.put("middleName", after.getMiddlename());
                });

        Optional.ofNullable(before.getLastname())
                .filter(value -> !value.equals(after.getLastname()))
                .ifPresent(value -> {
                    beforeState.put("lastName", before.getLastname());
                    afterState.put("lastName", after.getLastname());
                });

        Optional.ofNullable(before.getEmail())
                .filter(value -> !value.equals(after.getEmail()))
                .ifPresent(value -> {
                    beforeState.put("email", before.getEmail());
                    afterState.put("email", after.getEmail());
                });

        Optional.ofNullable(before.getMobile())
                .filter(value -> !value.equals(after.getMobile()))
                .ifPresent(value -> {
                    beforeState.put("mobile", before.getMobile());
                    afterState.put("mobile", after.getMobile());
                });

        Optional.ofNullable(before.getPassword())
                .filter(value -> !value.equals(after.getPassword()))
                .ifPresent(value -> {
                    beforeState.put("password", "********");
                    afterState.put("password", "PASSWORD_CHANGED");
                });
        afterState.put("identifier", "AFTER");

        // Create an array-like structure with two elements: beforeState and afterState
        List<Map<String, Object>> arryList = List.of(beforeState, afterState);

        // ObjectMapper objectMapper = new ObjectMapper();
        String metadata = new ObjectMapper().writeValueAsString(arryList);
        AuditEvent auditEvent = AuditEvent.builder()
                .action(AuditAction.UPDATE)
                .entityType("User")
                .entityId(null)
                .httpMethod(httpRequest.getMethod())
                .endpoint(httpRequest.getRequestURI())
                .ipAddress(httpRequest.getRemoteAddr())
                .userAgent(httpRequest.getHeader("User-Agent"))
                .timestamp(Instant.now())
                .metadata(metadata)
                .build();
        return auditEvent;
    }

    public AuditEvent loginFailureLog(HttpServletRequest httpRequest) {
        AuditEvent auditEvent = AuditEvent.builder()
                .action(AuditAction.LOGIN_FAILED)
                .entityType("User")
                .httpMethod(httpRequest.getMethod())
                .endpoint(httpRequest.getRequestURI())
                .ipAddress(httpRequest.getRemoteAddr())
                .userAgent(httpRequest.getHeader("User-Agent"))
                .timestamp(Instant.now())
                .description("Login failed. Either username or password is incorrect")
                .build();
        return auditEvent;
    }

    public AuditEvent otpSentLog(Long userId, String otp, HttpServletRequest httpRequest) {
        AuditEvent auditEvent = AuditEvent.builder()
                .action(AuditAction.OTP_SENT)
                .userId(userId)
                .entityType("Redis")
                .httpMethod(httpRequest.getMethod())
                .endpoint(httpRequest.getRequestURI())
                .ipAddress(httpRequest.getRemoteAddr())
                .userAgent(httpRequest.getHeader("User-Agent"))
                .timestamp(Instant.now())
                .metadata(otp)
                .description("OTP sent successfully")
                .build();
        return auditEvent;
    }

    public AuditEvent otpResendLog(Long userId, String otp, HttpServletRequest httpRequest) {
        AuditEvent auditEvent = AuditEvent.builder()
                .action(AuditAction.OTP_RESEND)
                .userId(userId)
                .entityType("Redis")
                .httpMethod(httpRequest.getMethod())
                .endpoint(httpRequest.getRequestURI())
                .ipAddress(httpRequest.getRemoteAddr())
                .userAgent(httpRequest.getHeader("User-Agent"))
                .timestamp(Instant.now())
                .metadata(otp)
                .description("OTP resend successfully")
                .build();
        return auditEvent;
    }

    private void trackActiveUsers(AuditEvent event) {
        if (event.getUserId() == null)
            return;

        // Unique active users per district (Set)
        if (event.getDistrictId() != null) {
            String districtKey = "active:district:" + event.getDistrictId();
            redis.addToSet(districtKey, event.getUserId().toString(), 5, TimeUnit.MINUTES);
        }

        // Global active users set
        redis.addToSet("active:users", event.getUserId().toString(), 5, TimeUnit.MINUTES);
    }

    private void incrementMetrics(AuditEvent event) {
        String day = LocalDate.now().toString();

        // Daily total actions
        redis.increment("audit:daily:" + day);

        // Daily per role
        if (event.getRole() != null) {
            redis.increment("audit:daily:role:" + day + ":" + event.getRole());
        }

        // Daily per district
        if (event.getDistrictId() != null) {
            redis.increment("audit:daily:district:" + day + ":" + event.getDistrictId());
        }

        // Daily per tehsil
        if (event.getTehsilId() != null) {
            redis.increment("audit:daily:tehsil:" + day + ":" + event.getTehsilId());
        }

        // Daily per village
        if (event.getVillageId() != null) {
            redis.increment("audit:daily:village:" + day + ":" + event.getVillageId());
        }
    }
}
