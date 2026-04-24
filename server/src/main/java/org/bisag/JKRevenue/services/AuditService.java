package org.bisag.JKRevenue.services;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.bisag.JKRevenue.audit.AuditEvent;
import org.bisag.JKRevenue.audit.AuditLogMapper;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.AuditAction;
import org.bisag.JKRevenue.repository.AuditLogRepository;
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
    private final ObjectMapper objectMapper;

    private static final List<String> IP_HEADERS = List.of(
            "X-Forwarded-For",
            "X-Real-IP",
            "CF-Connecting-IP", // Cloudflare
            "True-Client-IP" // Akamai
    );

    private String getClientIp(HttpServletRequest request) {
        for (String header : IP_HEADERS) {
            String value = request.getHeader(header);
            if (value != null && !value.isBlank()) {
                return value.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }

    private String normalize(String ua) {
        return ua == null ? "" : ua.toLowerCase();
    }

    private String getDeviceType(String userAgent) {
        String ua = normalize(userAgent);

        if (ua.isEmpty())
            return "Unknown";

        if (ua.contains("ipad") || ua.contains("tablet"))
            return "Tablet";

        if (ua.contains("mobi") || ua.contains("android") || ua.contains("iphone") || ua.contains("windows phone"))
            return "Mobile";

        return "Desktop";
    }

    private String getPlatform(String userAgent) {
        String ua = normalize(userAgent);

        if (ua.isEmpty())
            return "Unknown";

        if (ua.contains("android"))
            return "Android";
        if (ua.contains("iphone") || ua.contains("ipad"))
            return "iOS";
        if (ua.contains("windows phone"))
            return "Windows Phone";
        if (ua.contains("windows"))
            return "Windows";
        if (ua.contains("mac os x"))
            return "macOS";
        if (ua.contains("linux"))
            return "Linux";

        return "Unknown";
    }

    private String getBrowserType(String userAgent) {
        String ua = normalize(userAgent);

        if (ua.isEmpty())
            return "Unknown";

        if (ua.contains("edg/"))
            return "Edge";
        if (ua.contains("opr") || ua.contains("opera"))
            return "Opera";
        if (ua.contains("brave"))
            return "Brave";
        if (ua.contains("chrome") && !ua.contains("edg/"))
            return "Chrome";
        if (ua.contains("firefox"))
            return "Firefox";
        if (ua.contains("safari") && !ua.contains("chrome"))
            return "Safari";
        if (ua.contains("msie") || ua.contains("trident"))
            return "Internet Explorer";

        return "Unknown";
    }

    private String toJson(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            // log.error("Audit metadata serialization failed: {}", e.getMessage());
            return "{\"error\":\"metadata serialization failed\"}";
        }
    }

    private AuditEvent buildRequestEvent(AuditAction action, String entityType,
            String entityId, String description, String metadata,
            HttpServletRequest httpRequest) {
        String userAgent = httpRequest.getHeader("User-Agent");
        return AuditEvent.builder()
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .httpMethod(httpRequest.getMethod())
                .endpoint(httpRequest.getRequestURI())
                .browser(getBrowserType(userAgent))
                .os(getPlatform(userAgent))
                .device(getDeviceType(userAgent))
                .ipAddress(getClientIp(httpRequest))
                .userAgent(userAgent)
                .timestamp(Instant.now())
                .description(description)
                .metadata(metadata)
                .build();
    }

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

    public AuditEvent captureBeforeAfterDiff(User before, User after, String beforeVillages, String afterVillages,
            HttpServletRequest httpRequest)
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

        if (beforeVillages != null && !beforeVillages.equals(afterVillages)) {
            beforeState.put("villages", beforeVillages);
            afterState.put("villages", afterVillages);
        }

        // isActive
        if (before.getIsactive() != null && !before.getIsactive().equals(after.getIsactive())) {
            beforeState.put("isActive", before.getIsactive());
            afterState.put("isActive", after.getIsactive());
        }

        afterState.put("identifier", "AFTER");

        // Create an array-like structure with two elements: beforeState and afterState
        List<Map<String, Object>> arryList = List.of(beforeState, afterState);

        // ObjectMapper objectMapper = new ObjectMapper();
        String metadata = new ObjectMapper().writeValueAsString(arryList);
        String userAgent = httpRequest.getHeader("User-Agent");
        AuditEvent auditEvent = AuditEvent.builder()
                .action(AuditAction.UPDATE)
                .entityType("User")
                .entityId(null)
                .httpMethod(httpRequest.getMethod())
                .endpoint(httpRequest.getRequestURI())
                .browser(getBrowserType(userAgent))
                .os(getPlatform(userAgent))
                .device(getDeviceType(userAgent))
                .ipAddress(getClientIp(httpRequest))
                .userAgent(userAgent)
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
                .browser(getBrowserType(httpRequest.getHeader("User-Agent")))
                .os(getPlatform(httpRequest.getHeader("User-Agent")))
                .device(getDeviceType(httpRequest.getHeader("User-Agent")))
                .ipAddress(getClientIp(httpRequest))
                .userAgent(httpRequest.getHeader("User-Agent"))
                .timestamp(Instant.now())
                .description("Login failed. Either username or password is incorrect")
                .build();
        return auditEvent;
    }

    public AuditEvent otpSentLog(Long userId, String otp, HttpServletRequest httpRequest) {
        String userAgent = httpRequest.getHeader("User-Agent");
        AuditEvent auditEvent = AuditEvent.builder()
                .action(AuditAction.OTP_SENT)
                .userId(userId)
                .entityType("Redis")
                .httpMethod(httpRequest.getMethod())
                .endpoint(httpRequest.getRequestURI())
                .browser(getBrowserType(userAgent))
                .os(getPlatform(userAgent))
                .device(getDeviceType(userAgent))
                .ipAddress(getClientIp(httpRequest))
                .userAgent(userAgent)
                .timestamp(Instant.now())
                .metadata(otp)
                .description("OTP sent successfully")
                .build();
        return auditEvent;
    }

    public AuditEvent otpResendLog(Long userId, String otp, HttpServletRequest httpRequest) {
        String userAgent = httpRequest.getHeader("User-Agent");
        AuditEvent auditEvent = AuditEvent.builder()
                .action(AuditAction.OTP_RESEND)
                .userId(userId)
                .entityType("Redis")
                .httpMethod(httpRequest.getMethod())
                .endpoint(httpRequest.getRequestURI())
                .browser(getBrowserType(userAgent))
                .os(getPlatform(userAgent))
                .device(getDeviceType(userAgent))
                .ipAddress(getClientIp(httpRequest))
                .userAgent(userAgent)
                .timestamp(Instant.now())
                .metadata(otp)
                .description("OTP resend successfully")
                .build();
        return auditEvent;
    }

    // =========================================================
    // SSO AUDIT METHODS
    // =========================================================

    @Async
    public void auditSsoUserConsent(String ssoClientId, String username, Long userId,
            String ipAddress, String userAgent, HttpServletRequest httpRequest) {
        try {
            String metadata = toJson(Map.of(
                    "username", username,
                    "clientId", ssoClientId));

            AuditEvent event = AuditEvent.builder()
                    .action(AuditAction.SSO_USER_CONSENT)
                    .entityType("SsoClient")
                    .entityId(ssoClientId)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .endpoint(httpRequest.getRequestURI())
                    .httpMethod(httpRequest.getMethod())
                    .browser(getBrowserType(userAgent))
                    .os(getPlatform(userAgent))
                    .device(getDeviceType(userAgent))
                    .timestamp(Instant.now())
                    .description("User granted consent for SSO client: " + ssoClientId)
                    .metadata(metadata)
                    .userId(userId)
                    .isAuthenticated(true)
                    .isSso(true)
                    .build();

            publish(event);
        } catch (Exception e) {
            // log.error("SSO audit failed | action=SSO_USER_CONSENT | client={} |
            // error={}",
            // ssoClientId, e.getMessage());
        }
    }

    @Async
    public void auditSsoAuthSuccess(String ssoClientId, Long userId,
            String username, HttpServletRequest httpRequest) {
        try {
            String metadata = toJson(Map.of(
                    "username", username,
                    "clientId", ssoClientId));

            AuditEvent event = buildRequestEvent(
                    AuditAction.SSO_AUTH_SUCCESS, "SsoClient", ssoClientId,
                    "SSO authentication successful for client: " + ssoClientId,
                    metadata, httpRequest);
            event.setSso(true);
            event.setUserId(userId);
            event.setAuthenticated(true);

            publish(event);
        } catch (Exception e) {
            // log.error("SSO audit failed | action=SSO_AUTH_SUCCESS | client={} | user={} |
            // error={}",
            // ssoClientId, username, e.getMessage());
        }
    }

    @Async
    public void auditSsoAuthFailed(String ssoClientId, String username, Long userId,
            String failureReason, HttpServletRequest httpRequest) {
        try {
            String metadata = toJson(Map.of(
                    "username", username != null ? username : "unknown",
                    "clientId", ssoClientId != null ? ssoClientId : "unknown",
                    "failureReason", failureReason != null ? failureReason : "unknown"));

            AuditEvent event = buildRequestEvent(
                    AuditAction.SSO_AUTH_FAILED, "SsoClient",
                    ssoClientId,
                    "SSO authentication failed: " + failureReason,
                    metadata, httpRequest);

            event.setSso(true);
            event.setUserId(userId);
            event.setAuthenticated(false);

            publish(event);
        } catch (Exception e) {
            // log.error("SSO audit failed | action=SSO_AUTH_FAILED | client={} | error={}",
            // ssoClientId, e.getMessage());
        }
    }

    @Async
    public void auditSsoTokenExchange(String ssoClientId, String username, Long userId,
            HttpServletRequest httpRequest) {
        try {
            String metadata = toJson(Map.of(
                    "username", username,
                    "clientId", ssoClientId));

            AuditEvent event = buildRequestEvent(
                    AuditAction.SSO_TOKEN_EXCHANGE, "SsoClient", ssoClientId,
                    "SSO token exchange successful for client: " + ssoClientId,
                    metadata, httpRequest);
            event.setUserId(userId);
            event.setAuthenticated(true);
            event.setSso(true);
            publish(event);
        } catch (Exception e) {
            // log.error("SSO audit failed | action=SSO_TOKEN_EXCHANGE | client={} |
            // error={}",
            // ssoClientId, e.getMessage());
        }
    }

    @Async
    public void auditSsoTokenExchangeFailed(String ssoClientId, String failureReason, Long userId,
            HttpServletRequest httpRequest) {
        try {
            String metadata = toJson(Map.of(
                    "clientId", ssoClientId != null ? ssoClientId : "unknown",
                    "failureReason", failureReason != null ? failureReason : "unknown"));

            AuditEvent event = buildRequestEvent(
                    AuditAction.SSO_TOKEN_EXCHANGE_FAILED, "SsoClient",
                    ssoClientId,
                    "SSO token exchange failed: " + failureReason,
                    metadata, httpRequest);

            event.setSso(true);
            event.setUserId(userId);
            event.setAuthenticated(false);

            publish(event);
        } catch (Exception e) {
            // log.error("SSO audit failed | action=SSO_TOKEN_EXCHANGE_FAILED | client={} |
            // error={}",
            // ssoClientId, e.getMessage());
        }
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
