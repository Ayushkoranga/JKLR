package org.bisag.JKRevenue.audit;

import java.time.Instant;
import java.util.List;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.bisag.JKRevenue.services.AuditService;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditService auditService;
    private final HttpServletRequest request;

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

    @Around("@annotation(auditable)")
    public Object audit(ProceedingJoinPoint pjp, Auditable auditable) throws Throwable {

        Object result = pjp.proceed();

        String userAgent = request.getHeader("User-Agent");

        AuditEvent event = AuditEvent.builder()
                .action(auditable.action())
                .entityType(auditable.entityType())
                .httpMethod(request.getMethod())
                .endpoint(request.getRequestURI())
                .browser(getBrowserType(userAgent))
                .os(getPlatform(userAgent))
                .device(getDeviceType(userAgent))
                .ipAddress(getClientIp(request))
                .userAgent(userAgent)
                .timestamp(Instant.now())
                .build();

        auditService.publish(event);
        return result;
    }
}
