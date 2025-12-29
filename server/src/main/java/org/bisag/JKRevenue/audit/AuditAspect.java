package org.bisag.JKRevenue.audit;

import java.time.Instant;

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

    @Around("@annotation(auditable)")
    public Object audit(ProceedingJoinPoint pjp, Auditable auditable) throws Throwable {

        Object result = pjp.proceed();

        AuditEvent event = AuditEvent.builder()
                .action(auditable.action())
                .entityType(auditable.entityType())
                .httpMethod(request.getMethod())
                .endpoint(request.getRequestURI())
                .ipAddress(request.getRemoteAddr())
                .userAgent(request.getHeader("User-Agent"))
                .timestamp(Instant.now())
                .build();

        auditService.publish(event);
        return result;
    }
}
